package com.example.flowervision.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.databinding.CardViewTableBinding
import com.example.flowervision.domain.comparison.ComparisonItem

class TableCardAdapter(
    private val data: List<ComparisonItem>,
    private val onClickListener: ((ComparisonItem) -> Unit)? = null
) : RecyclerView.Adapter<TableCardAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = CardViewTableBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        holder.binding.flower = data[position]
        holder.binding.flowerImageView.load(data[position].defaultImage){
            crossfade(true)
        }

        data[position].data?.let { value ->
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
            onClickListener?.invoke(data[position])
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    inner class ViewHolder(val binding: CardViewTableBinding) : RecyclerView.ViewHolder(binding.root)
}