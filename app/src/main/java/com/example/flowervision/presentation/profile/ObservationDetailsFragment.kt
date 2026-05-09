package com.example.flowervision.presentation.profile

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.lifecycle.lifecycleScope
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.databinding.FragmentObservationDetailsBinding
import com.example.flowervision.domain.profile.Observation
import kotlinx.coroutines.launch

class ObservationDetailsFragment : Fragment() {

    private lateinit var _observation: Observation
    private var _binding: FragmentObservationDetailsBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _observation = ObservationDetailsFragmentArgs.fromBundle(requireArguments()).observation
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentObservationDetailsBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            binding.cardImageView.load(_observation.defaultPicture){
                crossfade(true)
            }
            binding.nameTextView.text = _observation.commonName ?: "-"
            binding.scientificNameTextView.text = _observation.scientificName ?: "-"
            binding.dateTimeTextView.text = _observation.date
            binding.locationTextView.text = _observation.location ?: "-"

            binding.webView.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
            }
            binding.webView.loadUrl("file:///android_asset/map.html")
            binding.webView.webViewClient = object : WebViewClient(){
               override fun onPageFinished(view: WebView?, url: String?) {
                   binding.webView.evaluateJavascript(
                       "init(${_observation.lat ?: 47.4987}, ${_observation.long ?: 19.0412});", null)
                   if (_observation.lat != null && _observation.long != null) {
                       binding.webView.evaluateJavascript("setMarker(${_observation.lat}, ${_observation.long});", null)
                   }
               }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.webView.apply {
            stopLoading()
            clearHistory()
            removeAllViews()
            destroy()
        }
        _binding = null
    }
}