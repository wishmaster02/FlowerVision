package com.example.flowervision.presentation.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentSearchBinding
import com.example.flowervision.presentation.adapters.FlowerPagingAdapter
import com.example.flowervision.presentation.util.Filter
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private val viewModel: SearchViewModel by viewModels()
    private var _binding: FragmentSearchBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val chipGroup: ChipGroup = binding.chipGroup
        val adapter = FlowerPagingAdapter(
            layoutId = R.layout.item_image,
            bind = { item, holder ->
                with(holder.itemView) {
                    findViewById<ImageView>(R.id.imageView).load(item?.defaultPicture) {
                        crossfade(true)
                    }
                }
            },
            onClickListener = { item ->
                item?.let { it ->
                    val action = SearchFragmentDirections.actionSearchFragmentToFlowerDetailsFragment(it)
                    findNavController().navigate(action)
                }
            }
        )
        val layoutManager = GridLayoutManager(requireContext(), 6)
        val lookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return when(position % 4){
                    0 -> 2
                    1 -> 4
                    2 -> 4
                    3 -> 2
                    else -> 2
                }
            }
        }
        layoutManager.spanSizeLookup = lookup
        binding.resultsRecyclerView.layoutManager = layoutManager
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
                adapter.loadStateFlow.collect { it ->
                    if (it.source.hasError) {
                        Snackbar.make(binding.root, R.string.load_error_short, Snackbar.LENGTH_LONG).show()
                    }
                    binding.circularProgressIndicator.isVisible = it.source.refresh is LoadState.Loading
                    binding.linearProgressIndicator.isVisible = it.source.append is LoadState.Loading
                }
            }
        }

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
                        viewModel.setSelectedFilters(checkedIds)
                    }
                }
            }
        })
    }

    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.search_toolbar_menu, menu)

        val actionItem = menu.findItem(R.id.action_search)
        val searchView = actionItem.actionView as SearchView
        searchView.queryHint = requireContext().getString(R.string.search_here)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextChange(newText: String?): Boolean = false
            override fun onQueryTextSubmit(query: String?): Boolean {
                val success = viewModel.validateInput(query)
                if(success) {
                    val action = SearchFragmentDirections
                        .actionSearchFragmentToSearchResultFragment(query!!)
                    findNavController().navigate(action)
                } else {
                    Toast.makeText(requireContext(),
                        R.string.invalid_input_value,
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return true
            }
        })
    }

    override fun onStart() {
        super.onStart()
        val toolbar = requireActivity().findViewById<Toolbar>(R.id.toolbar)
        toolbar.setTitle(R.string.search)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
