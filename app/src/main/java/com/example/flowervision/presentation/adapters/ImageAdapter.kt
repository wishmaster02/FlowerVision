package com.example.flowervision.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import coil3.request.crossfade

class ImageAdapter(
    @LayoutRes private val layout: Int,
    private val images: List<String>,
    private val listener: ((Int) -> Unit)? = null
): RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val imageView = LayoutInflater.from(parent.context).inflate(layout, parent, false) as ImageView
        return ImageViewHolder(imageView)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val imageView = holder.imageView
        imageView.load(images[position]){
            crossfade(true)
        }
        imageView.setOnClickListener {
            listener?.invoke(position)
        }
    }

    override fun getItemCount(): Int {
        return images.size
    }

    class ImageViewHolder(val imageView: ImageView): RecyclerView.ViewHolder(imageView)
}