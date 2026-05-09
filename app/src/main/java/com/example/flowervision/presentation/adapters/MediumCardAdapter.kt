package com.example.flowervision.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.flowervision.databinding.CardViewMediumBinding

class MediumCardAdapter<T>(
    private val bind: (item: T, holer: ViewHolder) -> Unit,
    private val listener: ((Any?) -> Unit)? = null
) : RecyclerView.Adapter<MediumCardAdapter<T>.ViewHolder>() {

    private var _data: List<T> = emptyList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = CardViewMediumBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        bind(_data[position], holder)

        holder.itemView.setOnClickListener {
            listener?.invoke(_data[position])
        }
    }

    override fun getItemCount(): Int {
        return _data.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateItems(data: List<T>){
        _data = data
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: CardViewMediumBinding) : RecyclerView.ViewHolder(binding.root)
}