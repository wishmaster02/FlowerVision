package com.example.flowervision.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.flowervision.domain.Flower

class FlowerPagingAdapter(
    @LayoutRes
    private val layoutId: Int,
    private val bind: (item: Flower?, holder: ViewHolder) -> Unit,
    private val onClickListener: ((Flower?) -> Unit)? = null
): PagingDataAdapter<Flower, FlowerPagingAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder { //R.layout.item_image
        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        bind(getItem(position), holder)
        holder.itemView.setOnClickListener {
            onClickListener?.invoke(getItem(position))
        }
    }

    inner class ViewHolder(root: View): RecyclerView.ViewHolder(root)

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Flower>() {
            override fun areItemsTheSame(oldItem: Flower, newItem: Flower): Boolean {
                return oldItem.id == newItem.id
            }
            override fun areContentsTheSame(oldItem: Flower, newItem: Flower): Boolean {
                return oldItem == newItem
            }
        }
    }
}