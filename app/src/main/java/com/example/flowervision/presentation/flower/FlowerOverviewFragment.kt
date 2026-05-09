package com.example.flowervision.presentation.flower

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.core.graphics.drawable.toBitmap
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentTransaction.TRANSIT_FRAGMENT_OPEN
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import coil3.load
import coil3.request.allowHardware
import coil3.request.crossfade
import com.example.flowervision.R
import com.example.flowervision.data.toListOfPair
import com.example.flowervision.databinding.FragmentFlowerOverviewBinding
import com.example.flowervision.domain.Flower
import com.example.flowervision.domain.util.Converter.scientificNameToSlug
import com.example.flowervision.domain.util.Converter.toByteArray
import com.example.flowervision.presentation.adapters.ImageAdapter
import com.example.flowervision.presentation.util.UiState
import com.example.flowervision.presentation.util.LoadingDialogFragment
import dagger.hilt.android.AndroidEntryPoint

private const val ARG_PLANT = "plant"

@AndroidEntryPoint
class FlowerOverviewFragment : Fragment() {

    private var _plant: Flower? = null
    private lateinit var _dialog: AppCompatDialogFragment
    private val viewModel: FlowerOverviewViewModel by viewModels()
    private var _binding: FragmentFlowerOverviewBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            _plant = it.getParcelable(ARG_PLANT)
        }
        _plant?.let { value ->
            viewModel.setListener(value.id)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _dialog = LoadingDialogFragment()
        _binding = DataBindingUtil.inflate(inflater, R.layout.fragment_flower_overview, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewmodel = viewModel

        return binding.root
    }

    @SuppressLint("SetJavaScriptEnabled", "SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val layout = parentFragment?.view?.findViewById<LinearLayout>(R.id.rootLinearLayout)?.id

        viewModel.flowerData.observe(viewLifecycleOwner, Observer { value ->
            binding.imageView.load(value.data.defaultPicture) {
                allowHardware(false)
                crossfade(true)
            }
            binding.hardinessMapWebView.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
            }
            binding.hardinessMapWebView.loadUrl(value.data.hardinessMapUrl)

            if (value.data.medicinal == true) {
                binding.medicinalChip.visibility = View.VISIBLE
            }
            if (value.data.edible == true) {
                binding.edibleChip.visibility = View.VISIBLE
            }
            if (value.data.poisonousToHuman == true) {
                binding.poisonousChip.visibility = View.VISIBLE
            }
            if (value.data.distributions.isNotEmpty()) {
                val distributions = value.data.distributions
                viewModel.createVerticalColumnDiagram(distributions.toListOfPair()) { result ->
                    binding.chartView.setChart(result)
                }
                binding.observationsTextView.visibility = View.VISIBLE
                binding.chartView.visibility = View.VISIBLE
            }

            binding.floatingActionButton.setOnClickListener {
                _dialog.show(parentFragmentManager, null)
                val image = binding.imageView.drawable.toBitmap().toByteArray()
                viewModel.addFlowerToComparisonList(value, image) { result ->
                    _dialog.dismiss()
                    Toast.makeText(requireContext(), result, Toast.LENGTH_SHORT).show()
                }
            }

            if (value.pictures.flower.isNotEmpty() || value.pictures.leaf.isNotEmpty()) {
                binding.plantAnatomyTextView.visibility = View.VISIBLE
            }

            if (value.pictures.flower.isNotEmpty()) {
                val flowerImagesAdapter =
                    ImageAdapter(R.layout.item_image, value.pictures.flower) { position ->
                        layout?.let { it ->
                            val imageFragment = FlowerImageFragment.newInstance(
                                position, value.pictures.flower.toTypedArray()
                            )
                            parentFragmentManager
                                .beginTransaction()
                                .add(it, imageFragment)
                                .addToBackStack(null)
                                .setTransition(TRANSIT_FRAGMENT_OPEN)
                                .commit()
                        }
                    }
                binding.flowerImagesContainer.adapter = flowerImagesAdapter

                binding.flowerTextView.visibility = View.VISIBLE
                binding.flowerImagesContainer.visibility = View.VISIBLE
            }

            if (value.pictures.leaf.isNotEmpty()) {
                val leafImagesAdapter =
                    ImageAdapter(R.layout.item_image, value.pictures.leaf) { position ->
                        layout?.let { it ->
                            val imageFragment = FlowerImageFragment.newInstance(
                                position, value.pictures.leaf.toTypedArray()
                            )
                            parentFragmentManager
                                .beginTransaction()
                                .add(it, imageFragment)
                                .addToBackStack(null)
                                .setTransition(TRANSIT_FRAGMENT_OPEN)
                                .commit()
                        }
                    }
                binding.leafImagesContainer.adapter = leafImagesAdapter

                binding.leafTextView.visibility = View.VISIBLE
                binding.leafImagesContainer.visibility = View.VISIBLE
            }

            if (value.data.synonyms.isNotEmpty()) {
                binding.synonymsTextView.visibility = View.VISIBLE
                binding.synonymsTextViewValue.text = value.data.synonyms
            }
        })

        viewModel.state.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                is UiState.Loading -> {
                    _plant?.let { it ->
                        viewModel.loadContent(it.id, it.scientificNameToSlug())
                    }
                    binding.circularProgressIndicator.visibility = View.VISIBLE
                }
                is UiState.Error -> {
                    binding.circularProgressIndicator.visibility = View.GONE
                    binding.errorView.visibility = View.VISIBLE
                }
                else -> {
                    binding.circularProgressIndicator.visibility = View.GONE
                    binding.content.visibility = View.VISIBLE
                }
            }
        })

        viewModel.favorite.observe(viewLifecycleOwner, Observer { value ->
            when (value) {
                true -> binding.favoriteImageButton.setImageResource(R.drawable.ic_star_filled_orange)
                false -> binding.favoriteImageButton.setImageResource(R.drawable.ic_star_filled)
            }
        })

        binding.favoriteImageButton.setOnClickListener {
            _plant?.let { plant ->
                _dialog.show(parentFragmentManager, null)
                when (viewModel.favorite.value) {
                    true -> {
                        viewModel.removeFavorite(plant, onSuccessListener = { value ->
                            if (!value) Toast.makeText(requireContext(), R.string.failed_to_remove_favorite, Toast.LENGTH_LONG).show()
                            _dialog.dismiss()
                        })
                    }
                    else -> {
                        val img = binding.imageView.drawable.toBitmap().toByteArray()
                        viewModel.addFavorite(plant, img, onSuccessListener = { value ->
                            if (!value) Toast.makeText(requireContext(), R.string.failed_to_add_favorite, Toast.LENGTH_LONG).show()
                            _dialog.dismiss()
                        })
                    }
                }
            }
        }

        viewModel.isIncognitoModeEnabled.observe(viewLifecycleOwner, Observer { value ->
            when (value) {
                true -> {
                    binding.favoriteImageButton.isEnabled = false
                    binding.floatingActionButton.visibility = View.GONE
                }
                false -> {
                    binding.floatingActionButton.visibility = View.VISIBLE
                    binding.favoriteImageButton.isEnabled = true
                }
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.hardinessMapWebView.apply {
            stopLoading()
            clearHistory()
            removeAllViews()
            destroy()
        }
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        _plant?.let {
            viewModel.removeListener()
        }
    }

    companion object {

        @JvmStatic
        fun newInstance(plant: Flower) =
            FlowerOverviewFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_PLANT, plant)
                }
            }
    }
}