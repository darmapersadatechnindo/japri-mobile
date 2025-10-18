package com.versi05.japripay.home.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.versi05.japripay.databinding.ItemSliderHomeBinding
import androidx.core.net.toUri
import com.versi05.japripay.components.ImagesUtils.loadImage

class SliderProductAdapter(private val items: List<Map<String, String>>,
                           private val context: Context
) :
    RecyclerView.Adapter<SliderProductAdapter.SliderViewHolder>() {
    inner class SliderViewHolder(private val binding: ItemSliderHomeBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Map<String, String>) {
           context.loadImage(
               item["image"].toString(),
               binding.image,
               isCircle = true
           )

            binding.image.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, item["link"]?.toUri())
                try {
                    context.startActivity(intent)
                } catch (_: ActivityNotFoundException) {

                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        val binding = ItemSliderHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SliderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}