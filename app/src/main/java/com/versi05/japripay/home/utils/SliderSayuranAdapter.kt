package com.versi05.japripay.home.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ItemSliderHomeBinding

class SliderSayuranAdapter(private val items: List<Map<String, String>>,
                           private val context: Context
) :
    RecyclerView.Adapter<SliderSayuranAdapter.SliderViewHolder>() {
    inner class SliderViewHolder(private val binding: ItemSliderHomeBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Map<String, String>) {
            context.loadImage(
                item["image"].toString(),
                binding.image,
                isCircle = true
            )

            binding.image.setOnClickListener {
                val category = item["link"]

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