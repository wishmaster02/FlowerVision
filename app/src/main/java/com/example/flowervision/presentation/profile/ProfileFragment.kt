package com.example.flowervision.presentation.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import coil3.load
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentProfileBinding
import com.example.flowervision.presentation.MainViewModel
import com.example.flowervision.presentation.adapters.ProfilePagerAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private val activityViewModel: MainViewModel by activityViewModels()
    private var _binding: FragmentProfileBinding? = null
    val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        val pager = binding.viewPager
        val tabLayout = binding.tabLayout

        pager.adapter = ProfilePagerAdapter(this@ProfileFragment)
        TabLayoutMediator(tabLayout, pager) { tab, position ->
            when(position){
                0 -> tab.text = getString(R.string.observations)
                1 -> tab.text = getString(R.string.favorites)
            }
        }.attach()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED){
                activityViewModel.authState.collect { user ->
                    user?.let { it ->
                        binding.profileImage.load(it.photoUrl)
                        binding.usernameTextView.text = it.displayName ?: ""
                        binding.emailTextView.text = it.email ?: ""
                    }
                }
            }
        }

        binding.settingsButton.setOnClickListener {
            val action = ProfileFragmentDirections.actionProfileFragmentToSettingsFragment()
            findNavController().navigate(action)
        }

        binding.logoutButton.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.sign_out)
                .setMessage(R.string.sign_out_confirm)
                .setNegativeButton(R.string.cancel) { dialog, which ->
                    dialog.cancel()
                }
                .setPositiveButton(R.string.yes) { dialog, which ->
                    activityViewModel.signOut()
                }.show()
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}