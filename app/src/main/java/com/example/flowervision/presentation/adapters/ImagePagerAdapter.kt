package com.example.flowervision.presentation.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.constraintlayout.widget.ConstraintLayout
import coil3.load
import coil3.request.crossfade
import com.example.flowervision.R

class ImagePagerAdapter(
    private val images: List<Uri>
): RecyclerView.Adapter<ImagePagerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val root = LayoutInflater.from(parent.context).inflate(R.layout.item_pager_image, parent, false) as ConstraintLayout
        return ViewHolder(root)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val imageView = holder.itemView.findViewById<ImageView>(R.id.imageView)
        imageView.load(images[position]){
            crossfade(true)
        }
    }

    override fun getItemCount(): Int {
        return images.size
    }

    inner class ViewHolder(constraintLayout: ConstraintLayout): RecyclerView.ViewHolder(constraintLayout)
}