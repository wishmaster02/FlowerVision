package com.example.flowervision.presentation.compare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.flowervision.R
import com.example.flowervision.databinding.FragmentCompareBinding
import com.example.flowervision.presentation.adapters.TableCardListAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CompareFragment : Fragment() {

    private val viewModel: CompareViewModel by viewModels()
    private var _adapter: TableCardListAdapter? = null
    private var _binding: FragmentCompareBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCompareBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _adapter = TableCardListAdapter { item ->
            viewModel.removeItem(item) { result ->
                if (!result) Toast.makeText(
                    requireContext(),
                    R.string.failed_to_remove_comaprison_item,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        binding.contentRecyclerView.adapter = _adapter
    }

    override fun onResume() {
        super.onResume()
        viewModel.provideCompareItemsStream().observe(viewLifecycleOwner) { value ->
            binding.cover.isVisible = value.isEmpty()
            _adapter!!.submitList(value)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _adapter = null
        _binding = null
    }
}