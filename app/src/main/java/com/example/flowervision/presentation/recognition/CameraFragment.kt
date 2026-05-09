package com.example.flowervision.presentation.recognition

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.flowervision.databinding.FragmentCameraBinding
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

@AndroidEntryPoint
class CameraFragment : Fragment() {

    private lateinit var _cameraProviderFuture: ListenableFuture<ProcessCameraProvider>
    private lateinit var _imageCapture: ImageCapture
    private var _binding: FragmentCameraBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.imageCaptureButton.setOnClickListener {
            takePicture()
        }
        startCamera()
    }

    private fun takePicture() {
        val fileName = "${SimpleDateFormat(
            FILENAME_FORMAT, 
            Locale.getDefault()
        ).format(System.currentTimeMillis())}.jpg"

        val outputOptions = ImageCapture
            .OutputFileOptions
            .Builder(File(requireContext().cacheDir, fileName))
            .build()

        _imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e(TAG, exc.message, exc)
                }
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    output.savedUri?.let { it ->
                        val action = CameraFragmentDirections.actionCameraFragmentToRecognitionFragment(it.path.toString(), true)
                        findNavController().navigate(action)
                    }
                }
            }
        )
    }

    private fun startCamera() {
        _cameraProviderFuture.addListener({
            val cameraProvider = _cameraProviderFuture.get()
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            _imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setJpegQuality(75)
                .build()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(viewLifecycleOwner, cameraSelector, preview, _imageCapture)
            } catch (ex: Exception) {
                Log.e(TAG, ex.message.toString())
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val TAG = "CameraFragment"
        const val FILENAME_FORMAT = "yyyyMMddHHmmss"
    }
}