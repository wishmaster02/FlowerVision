package com.example.flowervision.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.RecyclerView

class DefaultCardAdapter<T>(
    @LayoutRes
    private val layout: Int,
    private val data: List<T>,
    private val bind: (item: T, holder: ViewHolder) -> Unit,
    private val onClickListener: ((Any?) -> Unit)? = null
): RecyclerView.Adapter<DefaultCardAdapter<T>.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        bind(data[position], holder)

        holder.itemView.setOnClickListener {
            onClickListener?.invoke(data[position])
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    inner class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView)
}