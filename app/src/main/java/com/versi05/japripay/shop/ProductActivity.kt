package com.versi05.japripay.shop

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StrikethroughSpan
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.versi05.japripay.R
import com.versi05.japripay.auth.AuthActivity
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.chat.ViewChatActivity
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ActivityProductBinding
import com.versi05.japripay.databinding.ItemImageBinding
import com.versi05.japripay.databinding.ItemReviewBinding
import com.versi05.japripay.databinding.ItemVariantBinding
import com.versi05.japripay.libs.SessionManager.getCode
import com.versi05.japripay.libs.SessionManager.isLogin
import com.versi05.japripay.libs.TextUtils.formatNumber
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.libs.TextUtils.md5
import com.versi05.japripay.rest.PrimaryServer.countCart
import com.versi05.japripay.rest.PrimaryServer.productDetail
import com.versi05.japripay.service.SupabaseUtils.upsertUser
import kotlinx.coroutines.launch

class ProductActivity : BaseActivity() {
    private lateinit var binding: ActivityProductBinding
    var isLight = false
    var isLike = false
    private lateinit var dots: Array<ImageView?>
    private lateinit var start: Array<ImageView?>
    private lateinit var imageAdapter : BaseAdapter<ItemImageBinding>
    private lateinit var variantAdapter : BaseAdapter<ItemVariantBinding>
    private lateinit var reviewAdapter : BaseAdapter<ItemReviewBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.main)
        lightMode(false)
        binding.back.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("cart_updated", true)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
        binding.search.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                val intent = Intent(this, PencarianActivity::class.java)
                launcher.launch(intent)
            }
            binding.search.clearFocus()
        }
        binding.search.setOnClickListener {
            val intent = Intent(this, PencarianActivity::class.java)
            launcher.launch(intent)
            binding.search.clearFocus()
        }
        imageAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemImageBinding::inflate,
            bind = { binding, item ->
                loadImage(
                    item.getString("url"),
                    binding.images,
                    true)
            }
        )
        variantAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemVariantBinding::inflate,
            bind = { binding, item ->
                binding.text.text = item.getString("variant_name")
            }
        )
        reviewAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemReviewBinding::inflate,
            bind = { binding, item ->
                binding.name.text = item.getString("user")
                binding.text.text = item.getString("comment")
                loadImage(
                    item.getString("image"),
                    binding.image,
                    true)
                start = arrayOfNulls(item.getInt("rating"))
                binding.start.removeAllViews()
                for (i in 0 until item.getInt("rating")) {
                    start[i] = ImageView(this).apply {
                        setImageDrawable(
                            ContextCompat.getDrawable(
                                this@ProductActivity,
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
            val data = productDetail(intent.getStringExtra("id").toString())
            val product = data.getJSONObject("product")
            val image = data.getJSONArray("image")
            val variant = data.getJSONArray("variant")
            val seller = data.getJSONObject("seller")
            val address = data.getJSONObject("address")
            val review = data.getJSONArray("review")
            reviewAdapter.updateDataFromJsonArray(review)
            binding.lnChat.setOnClickListener {
                if(isLogin()){
                    lifecycleScope.launch {
                        upsertUser(
                            seller.getString("code"),
                            seller.getString("phone"),
                            seller.getString("name"),
                            seller.getString("image"),
                            null
                        )
                    }
                    val intent = Intent(this@ProductActivity, ViewChatActivity::class.java)
                    intent.putExtra("code",seller.getString("code"))
                    intent.putExtra("name",seller.getString("name"))
                    intent.putExtra("image",seller.getString("image"))
                    launcher.launch(intent)
                }else{
                    val intent = Intent(this@ProductActivity, AuthActivity::class.java)
                    launcher.launch(intent)
                }
            }
            binding.listReview.apply {
                adapter = reviewAdapter
                layoutManager = LinearLayoutManager(
                    this@ProductActivity,
                    LinearLayoutManager.VERTICAL,
                    false
                )
            }
            if(product.getInt("min_price") == product.getInt("max_price")){
                if(product.getInt("discount_percent") > 0){
                    val normalPrices = product.getInt("min_price") - ((product.getInt("min_price") * product.getInt("discount_percent")) / 100)
                    binding.harga.text = formatRupiah(normalPrices.toString())
                }else{
                    binding.harga.text = formatRupiah(product.getInt("min_price").toString())
                }
            }else{
                if(product.getInt("discount_percent") > 0){
                    val minPrices = product.getInt("min_price") - ((product.getInt("min_price") * product.getInt("discount_percent")) / 100)
                    val maxPrices = product.getInt("max_price") - ((product.getInt("max_price") * product.getInt("max_price")) / 100)
                    binding.harga.text = formatRupiah(minPrices.toString()+ " - "+maxPrices.toString())
                }else{
                    binding.harga.text = formatRupiah(product.getString("min_price"))+" - "+ formatNumber(product.getString("max_price"))
                }
            }
            binding.title.text = product.getString("name")
            if(image.length() ==1){
                binding.images.visibility = VISIBLE
                loadImage(
                    image.getJSONObject(0).getString("url"),
                    binding.images,
                    true)
            }else{
                binding.lnImage.visibility = VISIBLE
                imageAdapter.updateDataFromJsonArray(image)
                setupDotsIndicator(image.length())
                setCurrentDot(0)
                binding.listImage.apply {
                    adapter = imageAdapter
                    layoutManager = LinearLayoutManager(
                        this@ProductActivity,
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )
                }
                binding.listImage.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                        super.onScrollStateChanged(recyclerView, newState)

                        if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                            val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                            val visiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition()

                            if (visiblePosition != RecyclerView.NO_POSITION) {
                                setCurrentDot(visiblePosition)
                            }
                        }
                    }
                })

            }
            binding.share.setOnClickListener {
                val url = "https://japrime.id/shopping/index.php?card=${md5(product.getString("code"))}/${getCode()}"

                val intent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, url)
                    type = "text/plain"
                }

                startActivity(Intent.createChooser(intent, "Bagikan lewat"))
            }
            binding.desc.text = product.getString("description").replace("\\n", "\n")
            binding.storeName.text = seller.getString("name")
            loadImage(
                seller.getString("image"),
                binding.iconStore,
                true)
            val kabupaten = address.getString("kabupaten")
                .replace("KABUPATEN ", "", ignoreCase = true)
                .replace("KOTA ", "", ignoreCase = true)
                .lowercase()
                .split(" ")
                .joinToString(" ") { it.replaceFirstChar { ch -> ch.uppercase() } }
                .trim()
            binding.storeLocation.text = kabupaten
            binding.ratting.text = product.getString("avg_rating")
            if(product.getInt("discount_percent") > 0){
                binding.discount.text = product.getString("discount_percent")+"%"
                val spannable = SpannableString(product.getString("min_price"))
                spannable.setSpan(StrikethroughSpan(), 0, spannable.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                binding.normalPrice.text = spannable
            }else{
                binding.discount.visibility = GONE
                binding.normalPrice.visibility = GONE
            }
            binding.visit.setOnClickListener {
                val intent = Intent(this@ProductActivity,StoreActivity::class.java)
                intent.putExtra("code",seller.getString("code"))
                intent.putExtra("name",seller.getString("name"))
                intent.putExtra("image",seller.getString("image"))
                launcher.launch(intent)
            }
            if(variant.length() == 1){
                binding.variant.visibility = VISIBLE
                binding.listVariant.visibility = GONE
                binding.variant.text = variant.getJSONObject(0).getString("variant_name")
            }else{
                binding.variant.visibility = GONE
                binding.listVariant.visibility = VISIBLE
                variantAdapter.updateDataFromJsonArray(variant)
                binding.listVariant.apply {
                    adapter = variantAdapter
                    layoutManager = GridLayoutManager(
                        this@ProductActivity,
                        3
                    )
                }
            }

        }
        binding.scrollView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            val alpha = when {
                scrollY <= 0 -> 0f
                scrollY in 1..300 -> scrollY / 300f
                else -> 1f
            }

            binding.lnBack.setBackgroundColor(
                Color.argb((alpha * 255).toInt(), 255, 255, 255)
            )
            if (scrollY > 300 && !isLight) {
                isLight = true
                lightMode(true)
                binding.back.setImageResource(R.drawable.back_blue)
                binding.back.background = null
                binding.cart.setImageResource(R.drawable.cart_blue)
                binding.space.visibility = GONE
                binding.lnSearch.visibility = VISIBLE
            } else if (scrollY <= 300 && isLight) {
                binding.space.visibility = VISIBLE
                binding.lnSearch.visibility = GONE
                isLight = false
                lightMode(false)
                binding.back.setImageResource(R.drawable.back)
                binding.cart.setImageResource(R.drawable.shopping_cart)
                binding.back.background = ContextCompat.getDrawable(this,R.drawable.bg_back)
            }
        }
        binding.cart.setOnClickListener {
            val intent = Intent(this, ShoppingChartActivity::class.java)
            launcher.launch(intent)
        }
        binding.like.setOnClickListener {
            if (!isLike) {
                binding.like.setImageResource(R.drawable.love)
                isLike = true
            } else {
                binding.like.setImageResource(R.drawable.icon_outline)
                isLike = false
            }
        }
        binding.lnCart.setOnClickListener {
            if(isLogin()){
                val dialog = CheckOutFragment()
                dialog.onItemClick = { ->
                    lifecycleScope.launch {
                        updateCount()
                    }
                }
                val bundle = Bundle()
                bundle.putString("product", intent.getStringExtra("id").toString())
                bundle.putString("type", "cart")
                bundle.putString("category", "umum")
                dialog.arguments = bundle
                dialog.show(supportFragmentManager, "CheckOutDialog")
            }else{
                val intent = Intent(this@ProductActivity, AuthActivity::class.java)
                launcher.launch(intent)
            }
        }
        binding.beliSekarang.setOnClickListener {
            if(isLogin()){
                val dialog = CheckOutFragment()
                dialog.onItemClick = { ->
                    lifecycleScope.launch {
                        updateCount()
                    }
                }
                val bundle = Bundle()
                bundle.putString("product", intent.getStringExtra("id").toString())
                bundle.putString("type", "pay")
                bundle.putString("category", "umum")
                dialog.arguments = bundle
                dialog.show(supportFragmentManager, "CheckOutDialog")
            }else{
                val intent = Intent(this@ProductActivity, AuthActivity::class.java)
                launcher.launch(intent)
            }

        }
        lifecycleScope.launch {
            updateCount()
        }
    }
    suspend fun updateCount() {
        val count = countCart()
        if (count.getInt("data") > 0) {
            binding.countCart.visibility = VISIBLE
            binding.countCart.text = count.getInt("data").toString()
        } else {
            binding.countCart.visibility = GONE
        }
    }
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            updateCount()
        }
    }
    private fun setupDotsIndicator(count: Int) {
        dots = arrayOfNulls(count)
        binding.dotsIndicator.removeAllViews()

        for (i in 0 until count) {
            dots[i] = ImageView(this).apply {
                setImageDrawable(
                    ContextCompat.getDrawable(
                        this@ProductActivity,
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
            binding.dotsIndicator.addView(dots[i])
        }
    }
    private fun setCurrentDot(index: Int) {
        for (i in dots.indices) {
            dots[i]?.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    if (i == index) R.drawable.dot_active else R.drawable.dot_inactive
                )
            )
        }
    }
    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("cart_updated", false) ?: false
                if (updated) {
                    lifecycleScope.launch {
                        //function here
                    }
                }
            }
        }
}