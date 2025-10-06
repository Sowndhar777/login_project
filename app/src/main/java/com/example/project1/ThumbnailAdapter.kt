package com.example.project1

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class ThumbnailAdapter(
    private val images: List<Int>,
    private val onThumbnailClick: (Int) -> Unit
) : RecyclerView.Adapter<ThumbnailAdapter.ThumbViewHolder>() {

    private var currentPosition = 0

    inner class ThumbViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivThumb: ImageView = itemView.findViewById(R.id.ivThumb)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThumbViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_thumbnail, parent, false)
        return ThumbViewHolder(view)
    }

    override fun onBindViewHolder(holder: ThumbViewHolder, position: Int) {
        holder.ivThumb.setImageResource(images[position])

        // Highlight current thumbnail
        holder.ivThumb.alpha = if (position == currentPosition) 1f else 0.5f

        holder.itemView.setOnClickListener {
            onThumbnailClick(position)
        }
    }
    override fun getItemCount() = images.size
    fun setCurrentPosition(pos: Int) {
        val prev = currentPosition
        currentPosition = pos
        notifyItemChanged(prev)
        notifyItemChanged(currentPosition)
    }
}
