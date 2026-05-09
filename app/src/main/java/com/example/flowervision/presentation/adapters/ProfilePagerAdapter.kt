package com.example.flowervision.presentation.adapters

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.flowervision.presentation.profile.FavoritesFragment
import com.example.flowervision.presentation.profile.ObservationsFragment

class ProfilePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun createFragment(position: Int): Fragment {
        return when (position){
            0 -> ObservationsFragment()
            else -> FavoritesFragment()
        }
    }

    override fun getItemCount(): Int {
        return 2
    }
}