package com.example.flowervision.presentation.recognition

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.core.view.isGone
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentRecognitionBinding
import com.example.flowervision.domain.Flower
import com.example.flowervision.presentation.adapters.LargeCardAdapter
import com.example.flowervision.presentation.adapters.MediumCardAdapter
import com.example.flowervision.presentation.util.UiState
import com.example.flowervision.presentation.util.LoadingDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlin.properties.Delegates

@AndroidEntryPoint
class RecognitionFragment : Fragment() {

    private val viewModel: RecognitionViewModel by viewModels()
    private lateinit var _imageUri: String
    private var _isCapturedImage by Delegates.notNull<Boolean>()
    private var _loadingDialog: LoadingDialogFragment? = null
    private var _binding: FragmentRecognitionBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _imageUri = RecognitionFragmentArgs.fromBundle(requireArguments()).pictureUri
        _isCapturedImage = RecognitionFragmentArgs.fromBundle(requireArguments()).isCapturedPicture
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _loadingDialog = LoadingDialogFragment()
        _binding = DataBindingUtil.inflate(inflater, R.layout.fragment_recognition, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.imageView.load(_imageUri) {
            crossfade(true)
        }
        viewModel.state.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                UiState.Loading -> {
                    binding.loadingProgressIndicator.visibility = View.VISIBLE
                    viewModel.recognize(_imageUri)
                }
                UiState.Error -> {
                    binding.loadingProgressIndicator.visibility = View.GONE
                    Snackbar.make(binding.root, R.string.load_error_short, Snackbar.LENGTH_SHORT).show()
                }
                else -> {
                    binding.loadingProgressIndicator.visibility = View.GONE
                    binding.scrollView.smoothScrollTo(0, 0)
                }
            }
        })
        viewModel.isGpsEnabled.observe(viewLifecycleOwner, Observer { value ->
            binding.gpsTextView.isGone = !value
        })
        viewModel.usePreciseMode.observe(viewLifecycleOwner, Observer { value ->
            when (value) {
                true -> setPrecisionMode()
                false -> setDefaultMode()
            }
        })
    }

    private fun setPrecisionMode() {
        val adapter = LargeCardAdapter { id ->
            id?.let { startBrowser("https://powo.science.kew.org/taxon/urn:lsid:ipni.org:names:$it") }
        }
        binding.recyclerView.adapter = adapter

        viewModel.plantNetData.observe(viewLifecycleOwner, Observer { value ->
            adapter.updateItems(value)
            if (value.isNotEmpty()) {
                if (!viewModel.isIncognitoModeEnabled && _isCapturedImage) {
                    binding.floatingActionButton.isGone = false
                }
                binding.floatingActionButton.setOnClickListener {
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.save_observation)
                        .setMessage(R.string.save_observation_question)
                        .setNegativeButton(R.string.cancel) { dialog, which ->
                            dialog.cancel()
                        }.setPositiveButton(R.string.yes) { dialog, which ->
                            _loadingDialog?.show(parentFragmentManager, null)
                            viewModel.saveObservation(_imageUri, value[0], viewModel.locationData.value) { value ->
                                when (value) {
                                    true -> Toast.makeText(requireContext(), R.string.successfully_saved, Toast.LENGTH_SHORT).show()
                                    false -> Toast.makeText(requireContext(), R.string.save_failed, Toast.LENGTH_SHORT).show()
                                }
                                _loadingDialog?.dismiss()
                                findNavController().popBackStack()
                            }
                        }.show()
                }
            } else {
                Snackbar.make(binding.root, R.string.no_results, Snackbar.LENGTH_LONG).show()
            }
        })
    }

    private fun setDefaultMode() {
        val adapter = MediumCardAdapter<Flower>( { item, holder ->
            holder.binding.cardImage.load(item.defaultPicture) {
                crossfade(true)
            }
            holder.binding.nameTextView.text = item.commonName
            holder.binding.scientificTextView.text = item.scientificName
            holder.binding.familyTextView.text = item.family
            holder.binding.genusTextView.text = item.genus
        }, listener = { value ->
            val flowers = value as Flower
            val action = RecognitionFragmentDirections.actionRecognitionFragmentToFlowerDetailsFragment(flowers)
            findNavController().navigate(action)
        })
        binding.recyclerView.adapter = adapter

        viewModel.data.observe(viewLifecycleOwner, Observer { value ->
            adapter.updateItems(value)
            if (value.isEmpty()) {
                Snackbar.make(binding.root, R.string.no_results, Snackbar.LENGTH_LONG).show()
            }
        })
    }

    private fun startBrowser(url: String) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setData(url.toUri())
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _loadingDialog = null
        _binding = null
    }
}