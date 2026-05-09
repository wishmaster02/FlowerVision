package com.example.flowervision.presentation.flower

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.databinding.FragmentFlowerSpeciesBinding
import com.example.flowervision.domain.Flower
import com.example.flowervision.presentation.adapters.MediumCardAdapter
import com.example.flowervision.presentation.util.UiState
import dagger.hilt.android.AndroidEntryPoint

private const val ARG_ID = "id"
private const val ARG_GENUS = "genus"

@AndroidEntryPoint
class FlowerSpeciesFragment : Fragment() {

    private var id: Int? = null
    private var genus: String? = null
    private val viewModel: FlowerSpeciesViewModel by viewModels()
    private var _binding: FragmentFlowerSpeciesBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            genus = it.getString(ARG_GENUS)
            id = it.getInt(ARG_ID)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentFlowerSpeciesBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val cardAdapter = MediumCardAdapter<Flower>( { flower, holder ->
            holder.binding.cardImage.load(flower.defaultPicture){
                crossfade(true)
            }
            holder.binding.nameTextView.text = flower.commonName
            holder.binding.scientificTextView.text = flower.scientificName
            holder.binding.genusTextView.text = flower.genus
            holder.binding.familyTextView.text = flower.family
        }, listener = { it ->
            parentFragment?.let { fragment ->
                val action = FlowerDetailsFragmentDirections.actionFlowerDetailsFragmentSelf(it as Flower)
                fragment.findNavController().navigate(action)
            }
        })
        binding.recyclerView.adapter = cardAdapter

        viewModel.data.observe(viewLifecycleOwner, Observer { value ->
            binding.noResultsAvailableTextView.isVisible = value.isEmpty()
            cardAdapter.updateItems(value)
        })
        viewModel.state.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                is UiState.Loading -> {
                    genus?.let { genus ->
                        id?.let { id ->
                            viewModel.loadSpecies(id, genus)
                        }
                    }
                    binding.circularProgressIndicator.visibility = View.VISIBLE
                }
                is UiState.Error -> {
                    binding.circularProgressIndicator.visibility = View.GONE
                    binding.errorView.visibility = View.VISIBLE
                }
                else -> {
                    binding.circularProgressIndicator.visibility = View.GONE
                }
            }
        })
    }

    companion object {

        @JvmStatic
        fun newInstance(id: Int, genus: String) =
            FlowerSpeciesFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ID, id)
                    putString(ARG_GENUS, genus)
                }
            }
    }
}