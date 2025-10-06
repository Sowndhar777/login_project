package com.example.project1

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class SlideAdapter(
    private val images: List<Int>
) : RecyclerView.Adapter<SlideAdapter.SlideViewHolder>() {

    inner class SlideViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val bgImage: ImageView = itemView.findViewById(R.id.slideImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        SlideViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_slide, parent, false)
        )

    override fun onBindViewHolder(holder: SlideViewHolder, position: Int) {
        holder.bgImage.setImageResource(images[position])
    }

    override fun getItemCount() = images.size
}
