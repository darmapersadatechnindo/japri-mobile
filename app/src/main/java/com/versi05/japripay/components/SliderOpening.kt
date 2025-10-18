package com.versi05.japripay.components

import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.viewpager.widget.ViewPager
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ActivityMainBinding
import com.versi05.japripay.databinding.ItemSliderOpeningBinding
import com.versi05.japripay.rest.PrimaryServer.showSliderOpening
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SliderOpening(
    context: Context,
    viewPager: ViewPager2,
    linearLayout: LinearLayout,
    private val lifecycleOwner: LifecycleOwner
) {
    private lateinit var dots: Array<ImageView?>
    private lateinit var baseAdapter: BaseAdapter<ItemSliderOpeningBinding>
    private var sliderJob: Job? = null
    private var isSliderRunning = true
    private var myContext = context
    private var viewPagers = viewPager
    private var linearLayouts = linearLayout
    fun init() {
        baseAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemSliderOpeningBinding::inflate,
            bind = { binding, item ->
                binding.title.text = item.getString("title")
                binding.subTitle.text = item.getString("subTitle")
                myContext.loadImage(
                    item.getString("images"),
                    binding.images,
                    isCircleTop = false,
                    isCircle = false
                )
            }
        )
        loadData()

    }

    fun loadData() {
        lifecycleOwner.lifecycleScope.launch {
            val response = myContext.showSliderOpening()
            val data = response.getJSONArray("data")
            Log.d("resposneApi", data.toString())
            baseAdapter.updateDataFromJsonArray(data)
            viewPagers.adapter = baseAdapter
            setupDotsIndicator(data.length())
            setCurrentDot(0)
            viewPagers.registerOnPageChangeCallback(
                object : ViewPager2.OnPageChangeCallback() {
                    override fun onPageSelected(position: Int) {
                        setCurrentDot(position)
                    }
                }
            )
        }
        startAutoSlide()
    }

    private fun setupDotsIndicator(count: Int) {
        dots = arrayOfNulls(count)
        linearLayouts.removeAllViews()

        for (i in 0 until count) {
            dots[i] = ImageView(myContext).apply {
                setImageDrawable(
                    ContextCompat.getDrawable(
                        myContext,
                        R.drawable.dot_inactive
                    )
                )
                val params = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(8, 0, 8, 0)
                layoutParams = params
            }
            linearLayouts.addView(dots[i])
        }
    }

    private fun setCurrentDot(index: Int) {
        for (i in dots.indices) {
            dots[i]?.setImageDrawable(
                ContextCompat.getDrawable(
                    myContext,
                    if (i == index) R.drawable.dot_active else R.drawable.dot_inactive
                )
            )
        }
    }

    private fun startAutoSlide() {
        sliderJob?.cancel() // cancel jika sebelumnya ada
        sliderJob = lifecycleOwner.lifecycleScope.launch {
            while (isSliderRunning) {
                delay(5000L)
                val count = baseAdapter.itemCount
                val nextItem = (viewPagers.currentItem + 1) % count
                withContext(Dispatchers.Main) {
                    viewPagers.setCurrentItem(nextItem, true)
                }
            }
        }
    }
    fun stopAutoSlide() {
        isSliderRunning = false
        sliderJob?.cancel()
    }
}