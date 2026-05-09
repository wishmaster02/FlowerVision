package com.example.flowervision.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.flowervision.databinding.CardViewSmallBinding

class SmallCardAdapter<T>(
    private val data: List<T>,
    private val bind: (item: T, holer: ViewHolder) -> Unit,
    private val onClickListener: ((Any?) -> Unit)? = null,
    private val onLongClickListener: ((Any?) -> Unit)? = null
) : RecyclerView.Adapter<SmallCardAdapter<T>.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = CardViewSmallBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        bind(data[position], holder)
        holder.itemView.setOnClickListener {
            onClickListener?.invoke(data[position])
        }
        holder.itemView.setOnLongClickListener {
            onLongClickListener?.invoke(data[position])
            true
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    inner class ViewHolder(val binding: CardViewSmallBinding): RecyclerView.ViewHolder(binding.root)
}
