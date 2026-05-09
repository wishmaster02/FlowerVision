package com.example.flowervision.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.databinding.CardViewTableBinding
import com.example.flowervision.domain.comparison.ComparisonItem

class TableCardListAdapter(
    private val onClickListener: ((ComparisonItem) -> Unit)? = null
): ListAdapter<ComparisonItem, TableCardListAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = CardViewTableBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = getItem(position)

        holder.binding.flower = item
        holder.binding.flowerImageView.load(item.defaultImage){
            crossfade(true)
        }

        item.data?.let { value ->
            if(value.medicinal == true) holder.binding.medicinalChip.visibility = View.VISIBLE
            if(value.edible == true) holder.binding.edibleChip.visibility = View.VISIBLE
            if(value.poisonousToHuman == true) holder.binding.poisonousChip.visibility = View.VISIBLE

            holder.binding.indoorTextView.text = value.indoorFlower.toString()
            holder.binding.thornyTextView.text = value.thornyFlower.toString()
            holder.binding.invasiveTextView.text = value.invasiveFlower.toString()
            holder.binding.droughtTextView.text = value.droughtTolerant.toString()
            holder.binding.saltTextView.text = value.saltTolerant.toString()
        }

        holder.binding.closeButton.setOnClickListener {
            onClickListener?.invoke(item)
        }
    }

    inner class ViewHolder(val binding: CardViewTableBinding) : RecyclerView.ViewHolder(binding.root)

    class DiffCallback: DiffUtil.ItemCallback<ComparisonItem>(){
        override fun areItemsTheSame(
            oldItem: ComparisonItem,
            newItem: ComparisonItem
        ): Boolean {
            return oldItem.data!!.id == newItem.data!!.id
        }

        override fun areContentsTheSame(
            oldItem: ComparisonItem,
            newItem: ComparisonItem
        ): Boolean {
            return oldItem == newItem
        }
    }
}