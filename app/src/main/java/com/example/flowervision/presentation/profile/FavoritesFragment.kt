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
import com.example.flowervision.data.toFlower
import com.example.flowervision.databinding.FragmentFavoritesBinding
import com.example.flowervision.domain.profile.Favorite
import com.example.flowervision.presentation.adapters.SmallCardAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FavoritesFragment: Fragment() {

    private val viewModel: FavoritesViewModel by viewModels()
    private var _binding: FragmentFavoritesBinding? = null
    val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        viewModel.provideFavoriteStream().observe(viewLifecycleOwner) { value ->
            binding.favoriteTextView.isVisible = value.isEmpty()
            val cardAdapter = SmallCardAdapter(value,{ favorite, holder ->
                holder.binding.nameTextView.text = favorite.commonName
                holder.binding.cardImage.load(favorite.defaultPicture) {
                    crossfade(true)
                }
            }, onClickListener = { item ->
                val favorite = item as Favorite
                val action = ProfileFragmentDirections.actionProfileFragmentToFlowerDetailsFragment(favorite.toFlower())
                requireParentFragment().findNavController().navigate(action)
            }, onLongClickListener = { item ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.remove_favorite)
                    .setMessage(R.string.remove_favorite_question)
                    .setNegativeButton(R.string.cancel) { dialog, which ->
                        dialog.cancel()
                    }
                    .setPositiveButton(R.string.yes) { dialog, which ->
                        viewModel.removeFavorite(item as Favorite, onSuccessListener = { result ->
                            if (!result) Toast.makeText(requireContext(), R.string.failed_to_remove_favorite, Toast.LENGTH_LONG).show()
                        })
                    }.show()
            })
            binding.recyclerView.adapter = cardAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}