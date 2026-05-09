package com.example.flowervision.presentation.flower

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.flowervision.data.toListOfUri
import com.example.flowervision.databinding.FragmentPagerBinding
import com.example.flowervision.presentation.adapters.ImagePagerAdapter

private const val ARG_POSITION = "position"
private const val ARG_PICTURES = "pictures"

class FlowerImageFragment : Fragment() {

    private var position: Int? = null
    private var pictures: Array<String>? = null
    private var _binding: FragmentPagerBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            position = it.getInt(ARG_POSITION)
            pictures = it.getStringArray(ARG_PICTURES)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentPagerBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pictures?.let { pictures ->
            position?.let { pos ->
                val adapter = ImagePagerAdapter(pictures.toListOfUri())
                binding.viewPager.adapter = adapter
                binding.viewPager.setCurrentItem(pos, false)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {

        @JvmStatic
        fun newInstance(position: Int, pictures: Array<String>) =
            FlowerImageFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_POSITION, position)
                    putStringArray(ARG_PICTURES, pictures)
                }
            }
    }
}