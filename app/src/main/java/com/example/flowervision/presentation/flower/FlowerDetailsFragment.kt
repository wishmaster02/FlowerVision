package com.example.flowervision.presentation.flower

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentFlowerDetailsBinding
import com.example.flowervision.domain.Flower
import com.example.flowervision.presentation.adapters.FlowerPagerAdapter
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FlowerDetailsFragment : Fragment() {

    private lateinit var _plant: Flower
    private var _binding: FragmentFlowerDetailsBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _plant = FlowerDetailsFragmentArgs.fromBundle(requireArguments()).plant
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentFlowerDetailsBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onStart() {
        val toolbar = requireActivity().findViewById<Toolbar>(R.id.toolbar)
        toolbar.setTitle(_plant.commonName)
        super.onStart()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val pager = binding.viewPager
        val tabLayout = binding.tabLayout

        pager.adapter = FlowerPagerAdapter(this@FlowerDetailsFragment, _plant)
        TabLayoutMediator(tabLayout, pager) { tab, pos ->
            when (pos) {
                0 -> tab.text = getString(R.string.overview)
                1 -> tab.text = getString(R.string.care_guide)
                else -> tab.text = getString(R.string.relatives)
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}