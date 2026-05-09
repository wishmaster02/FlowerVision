package com.example.flowervision.presentation.adapters

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.flowervision.domain.Flower
import com.example.flowervision.presentation.flower.FlowerCareFragment
import com.example.flowervision.presentation.flower.FlowerOverviewFragment
import com.example.flowervision.presentation.flower.FlowerSpeciesFragment

class FlowerPagerAdapter(fragment: Fragment, private val flower: Flower) : FragmentStateAdapter(fragment){

    override fun createFragment(position: Int): Fragment {
        return when(position){
            0 -> FlowerOverviewFragment.newInstance(flower)
            1 -> FlowerCareFragment.newInstance(flower.id)
            else -> FlowerSpeciesFragment.newInstance(flower.id, flower.genus!!)
        }
    }

    override fun getItemCount(): Int {
        return 3
    }
}