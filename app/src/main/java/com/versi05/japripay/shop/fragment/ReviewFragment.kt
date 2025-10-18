package com.versi05.japripay.shop.fragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.FragmentReviewBinding
import com.versi05.japripay.databinding.ItemReviewBinding
import com.versi05.japripay.rest.PrimaryServer.review
import kotlinx.coroutines.launch


private const val ARG_PARAM1 = "code"

class ReviewFragment : Fragment() {

    private var code: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            code = it.getString(ARG_PARAM1)
        }
    }
    private lateinit var binding: FragmentReviewBinding
    private lateinit var reviewAdapter : BaseAdapter<ItemReviewBinding>
    private lateinit var start: Array<ImageView?>
    private lateinit var myContext : Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentReviewBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        reviewAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemReviewBinding::inflate,
            bind = { binding, item ->
                binding.name.text = item.getString("user")
                binding.text.text = item.getString("comment")
                if(item.isNull("image")){
                    binding.image.setImageDrawable(ContextCompat.getDrawable(myContext,R.drawable.img_user))
                }else{
                    myContext.loadImage(
                        item.getString("image"),
                        binding.image
                    )
                }
                start = arrayOfNulls(item.getInt("rating"))
                binding.start.removeAllViews()
                for (i in 0 until item.getInt("rating")) {
                    start[i] = ImageView(myContext).apply {
                        setImageDrawable(
                            ContextCompat.getDrawable(
                                myContext,
                                R.drawable.star
                            )
                        )
                        val params = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                        params.setMargins(8, 0, 8, 0)
                        layoutParams = params
                    }
                    binding.start.addView(start[i])
                }
            }
        )
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = myContext.review(code.toString())
            reviewAdapter.updateDataFromJsonArray(data.getJSONArray("data"))
            binding.listReview.apply {
                adapter = reviewAdapter
                layoutManager = LinearLayoutManager(
                    myContext,
                    LinearLayoutManager.VERTICAL,
                    false
                )
            }
        }
        return binding.root
    }
}