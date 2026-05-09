package com.example.flowervision.presentation.recognition

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentSelectionBinding
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private val REQUIRED_PERMISSIONS = mutableListOf(
    Manifest.permission.CAMERA,
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
).apply {
    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
        add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
    }
}.toTypedArray()

@AndroidEntryPoint
class SelectionFragment : Fragment() {

    private val viewModel: SelectionViewModel by viewModels()
    private var _binding: FragmentSelectionBinding? = null
    val binding get() = _binding!!
    private val pickMedia = registerForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        callback = { uri ->
            uri?.let { it ->
                lifecycleScope.launch {
                    val file = viewModel.saveToFile(it)
                    file?.let { it ->
                        val action = SelectionFragmentDirections.actionSelectionFragmentToRecognitionFragment(it.path, false)
                        findNavController().navigate(action)
                    }
                }
            }
        }
    )

    private val activityResultLauncher = registerForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            permissions.entries.forEach {
                if (it.key in REQUIRED_PERMISSIONS && !it.value) {
                    Snackbar.make(binding.root, R.string.grant_permissions, Snackbar.LENGTH_LONG).show()
                    return@registerForActivityResult
                }
            }
            binding.cameraImageButton.isEnabled = true
            binding.galleryImageButton.isEnabled = true
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentSelectionBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        binding.cameraImageButton.isEnabled = false
        binding.galleryImageButton.isEnabled = false

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityResultLauncher.launch(REQUIRED_PERMISSIONS)
        viewLifecycleOwner.lifecycleScope.launch {
            binding.cameraImageButton.setOnClickListener {
                val action = SelectionFragmentDirections.actionSelectionFragmentToCameraFragment()
                findNavController().navigate(action)
            }
            binding.galleryImageButton.setOnClickListener {
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }
}