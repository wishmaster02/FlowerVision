package com.example.flowervision.presentation.flower

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentFlowerCareBinding
import com.example.flowervision.presentation.util.UiState
import dagger.hilt.android.AndroidEntryPoint

private const val ARG_ID = "id"

@AndroidEntryPoint
class FlowerCareFragment : Fragment() {

    private var id: Int? = null
    private val viewModel: FlowerCareViewModel by viewModels()
    private var _binding: FragmentFlowerCareBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            id = it.getInt(ARG_ID)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = DataBindingUtil.inflate(inflater, R.layout.fragment_flower_care, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.state.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                is UiState.Loading -> {
                    id?.let { it ->
                        viewModel.loadCareGuide(it)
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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {

        @JvmStatic
        fun newInstance(id: Int) =
            FlowerCareFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ID, id)
                }
            }
    }
}