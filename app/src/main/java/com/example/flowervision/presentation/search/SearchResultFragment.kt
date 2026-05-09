package com.example.flowervision.presentation.search

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentSearchBinding
import com.example.flowervision.presentation.adapters.FlowerPagingAdapter
import com.example.flowervision.presentation.util.Filter
import com.example.flowervision.presentation.util.SortType
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchResultFragment : Fragment() {

    private var _index = -1
    private var _query: String? = null
    private val viewModel: SearchResultViewModel by viewModels()
    private var _binding: FragmentSearchBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _query = SearchResultFragmentArgs.fromBundle(requireArguments()).query
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val chipGroup = binding.chipGroup
        viewModel.selectedFilters.observe(viewLifecycleOwner, Observer { value ->
            viewModel.setSuppressCheckedStateChangedListener(true)
            chipGroup.children.forEach { it ->
                val chip = it as Chip
                chip.isChecked = chip.id in value
            }
            viewModel.setSuppressCheckedStateChangedListener(false)
        })

        viewModel.suppressCheckedStateChangedListener.observe(viewLifecycleOwner, Observer { value ->
            when(value){
                true -> chipGroup.setOnCheckedStateChangeListener(null)
                false -> {
                    chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
                        val checked = arrayOf<Boolean?>(null, null, null)
                        checkedIds.forEach { id ->
                            val chip = group.findViewById<Chip>(id)
                            val index = group.indexOfChild(chip)
                            checked[index] = true
                        }
                        val filter = Filter (
                            isEdible = checked[0],
                            isPoisonous = checked[1],
                            isIndoor = checked[2]
                        )
                        viewModel.setFilter(filter)
                        viewModel.setSelectedFilterIds(checkedIds)
                    }
                }
            }
        })

        val adapter = FlowerPagingAdapter(
            layoutId = R.layout.card_view_medium,
            bind = { item, holder ->
                with(holder.itemView) {
                    findViewById<ImageView>(R.id.card_image).load(item?.defaultPicture) {
                        crossfade(true)
                    }
                    findViewById<TextView>(R.id.nameTextView).text = item?.commonName
                    findViewById<TextView>(R.id.scientificTextView).text = item?.scientificName
                    findViewById<TextView>(R.id.genusTextView).text = item?.genus
                    findViewById<TextView>(R.id.familyTextView).text = item?.family
                }
            },
            onClickListener = { flower ->
                flower?.let { it ->
                    val action = SearchResultFragmentDirections.actionSearchResultFragmentToFlowerDetailsFragment(it)
                    findNavController().navigate(action)
                }
            }
        )

        binding.resultsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.resultsRecyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED){
                viewModel.items.collect { pagingData ->
                    adapter.submitData(pagingData)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED){
                adapter.loadStateFlow.collect {
                    if (it.source.hasError) {
                        Snackbar.make(binding.root, R.string.load_error_short, Snackbar.LENGTH_LONG).show()
                    }
                    val hasEmptyList = it.source.refresh is LoadState.NotLoading && adapter.itemCount == 0
                    binding.noResultsAvailableTextView.isVisible = hasEmptyList
                    binding.circularProgressIndicator.isVisible = it.source.refresh is LoadState.Loading
                    binding.linearProgressIndicator.isVisible = it.source.append is LoadState.Loading
                }
            }
        }

        viewModel.sortType.observe(viewLifecycleOwner, Observer { sortType ->
            _index = when(sortType){
                SortType.NONE -> 0
                SortType.COMMON_NAME -> 1
            }
        })
    }

    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.order_toolbar_menu, menu)

        val singleItems = arrayOf("None", "Common name")
        val menuItem = menu.findItem(R.id.action_filter)

        menuItem.setOnMenuItemClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Order items by")
                .setSingleChoiceItems(singleItems, _index) { dialog, which ->
                    _index = which
                }.setNegativeButton("Cancel") { dialog, which ->
                    dialog.cancel()
                }.setPositiveButton("OK") { dialog, which ->
                    when(_index) {
                        0 -> viewModel.setOrder(SortType.NONE)
                        //1 -> viewModel.setOrder(SortType.COMMON_NAME)
                    }
                }.show()
            true
        }
    }

    override fun onStart() {
        super.onStart()
        val toolbar = requireActivity().findViewById<Toolbar>(R.id.toolbar)
        toolbar.setTitle(_query)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}