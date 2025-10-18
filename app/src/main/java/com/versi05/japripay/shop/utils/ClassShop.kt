package com.versi05.japripay.shop.utils

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ListImageBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object ClassShop {

    private lateinit var imageAdapter: BaseAdapter<ListImageBinding>
    private val dataImages: MutableList<JSONObject> = mutableListOf()

    // callback ke Activity/Fragment buat buka gallery
    private var pickImageCallback: ((Int) -> Unit)? = null
    private var onDataUpdated: (() -> Unit)? = null

    @SuppressLint("UseKtx")
    fun Context.showImages(
        recyclerView: RecyclerView,
        onPickImage: (position: Int) -> Unit
    ) {
        pickImageCallback = onPickImage

        if (dataImages.isEmpty()) {
            // init data default
            listImages().forEach { dataImages.add(it) }
        }

        imageAdapter = BaseAdapter(
            items = dataImages,
            inflate = ListImageBinding::inflate,
            bind = { binding, json ->
                val uriStr = json.optString("uri", "")
                if (uriStr.isNotEmpty() && uriStr != "null") {
                    if(uriStr.startsWith("http")){
                        loadImage(uriStr,binding.image)
                    }else{
                        binding.image.setImageURI(Uri.parse(uriStr))
                    }
                } else {
                    binding.image.setImageDrawable(
                        ContextCompat.getDrawable(this, json.getInt("resId"))
                    )
                }
            }
        )

        recyclerView.apply {
            adapter = imageAdapter
            layoutManager = GridLayoutManager(this@showImages, 3)
        }

        imageAdapter.onItemClick = { _, holder ->
            val pos = holder.bindingAdapterPosition
            pickImageCallback?.invoke(pos)
        }
    }
    fun setOnDataUpdated(callback: () -> Unit) {
        onDataUpdated = callback
    }
    fun setImageUri(position: Int, url: String) {
        if (position < 0 || position >= dataImages.size) return
        val obj = dataImages[position]
        obj.put("uri", url)
        obj.put("uri", url)
        obj.remove("resId")
        imageAdapter.notifyItemChanged(position)
        onDataUpdated?.invoke()
    }

    private fun Context.imageObj(@DrawableRes resId: Int, localId: Int) = JSONObject().apply {
        put("id", localId)
        put("name", resources.getResourceEntryName(resId))
        put("resId", resId)
        put("uri", JSONObject.NULL)
    }

    private fun Context.listImages(): JSONArray = JSONArray().apply {
        put(imageObj(R.drawable.add_image, 1))
        put(imageObj(R.drawable.add_image, 2))
        put(imageObj(R.drawable.add_image, 3))
        put(imageObj(R.drawable.add_image, 4))
        put(imageObj(R.drawable.add_image, 5))
        put(imageObj(R.drawable.add_image, 6))
    }

    private fun JSONArray.forEach(block: (JSONObject) -> Unit) {
        for (i in 0 until length()) block(getJSONObject(i))
    }
    fun getImageData(): JSONArray {
        return JSONArray().apply {
            dataImages.forEach { put(it) }
        }
    }


}
