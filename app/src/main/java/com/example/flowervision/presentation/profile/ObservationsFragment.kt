package com.example.flowervision.presentation.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentObservationsBinding
import com.example.flowervision.domain.profile.Observation
import com.example.flowervision.presentation.adapters.SmallCardAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ObservationsFragment : Fragment() {

    private val viewModel: ObservationsViewModel by viewModels()
    private var _binding: FragmentObservationsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentObservationsBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        viewModel.provideObservationsStream().observe(viewLifecycleOwner) { value ->
            binding.observationsTextView.isVisible = value.isEmpty()
            val cardAdapter = SmallCardAdapter(value, { observation, holder ->
                holder.binding.nameTextView.text = observation.commonName
                holder.binding.cardImage.load(observation.defaultPicture){
                    crossfade(true)
                }
            }, onClickListener = { item ->
                val observation = item as Observation
                val action = ProfileFragmentDirections.actionProfileFragmentToObservationDetailsFragment(observation)
                requireParentFragment().findNavController().navigate(action)
            }, onLongClickListener = { item ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.delete_observation)
                    .setMessage(R.string.delete_observation_question)
                    .setNegativeButton(R.string.cancel) { dialog, which ->
                        dialog.cancel()
                    }
                    .setPositiveButton(R.string.yes) { dialog, which ->
                        viewModel.removeObservation(item as Observation, onSuccessListener = { success ->
                            if(!success) Toast.makeText(requireContext(), R.string.failed_to_remove_observation, Toast.LENGTH_SHORT).show()
                        })
                    }.show()
            })
            binding.imagesContainer.adapter = cardAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}