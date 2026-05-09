package com.example.flowervision.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.flowervision.R
import com.example.flowervision.databinding.CardViewLargeBinding
import com.example.flowervision.domain.PredictedFlower

class LargeCardAdapter(
    private val onClickListener: ((String?) -> Unit)? = null
): RecyclerView.Adapter<LargeCardAdapter.ViewHolder>() {

    private var data: List<PredictedFlower> = emptyList()
    private val viewPool = RecyclerView.RecycledViewPool()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = CardViewLargeBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val binding = holder.binding
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(binding.recyclerView.context, LinearLayoutManager.HORIZONTAL, false)
            setHasFixedSize(true)
            setRecycledViewPool(viewPool)
        }
        data[position].images.let { pictures ->
            binding.recyclerView.adapter = ImageAdapter(R.layout.item_card_image,pictures)
        }
        binding.commonNameTextView.text = data[position].commonName
        binding.scientificNameTextView.text = data[position].scientificName
        binding.probabilityScore.text = "${data[position].probabilityScore}%"

        holder.itemView.setOnClickListener {
            onClickListener?.invoke(data[position].id)
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateItems(newData: List<PredictedFlower>){
        data = newData
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: CardViewLargeBinding): RecyclerView.ViewHolder(binding.root)
}