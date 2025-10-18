package com.versi05.japripay.topbar

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import androidx.activity.OnBackPressedCallback
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ActivityJapripayBinding
import com.versi05.japripay.databinding.ItemCategoryBinding
import com.versi05.japripay.databinding.ItemCategoryBinding.inflate
import com.versi05.japripay.databinding.ItemNewsBinding
import com.versi05.japripay.databinding.ItemNewsBinding.inflate
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.home.utils.SliderHome
import com.versi05.japripay.japripay.PascabayarActivity
import com.versi05.japripay.japripay.PrabayarActivity
import com.versi05.japripay.japripay.TopBarActivity
import com.versi05.japripay.libs.SessionManager.getCode
import com.versi05.japripay.libs.TextUtils.formatIso
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.libs.ViewUtils.collapse
import com.versi05.japripay.libs.ViewUtils.expand
import com.versi05.japripay.libs.ViewUtils.rotateArrow
import com.versi05.japripay.rest.PrimaryServer.getCategory
import com.versi05.japripay.rest.PrimaryServer.getMember
import com.versi05.japripay.rest.PrimaryServer.getNews
import kotlinx.coroutines.launch
import java.net.URI
import kotlin.collections.remove

class JapripayActivity : BaseActivity() {
    private var isExpanded = false
    var isShowBalance = false
    var isLoadings = false
    private lateinit var categoryAdapter : BaseAdapter<ItemCategoryBinding>
    private lateinit var newsAdapter : BaseAdapter<ItemNewsBinding>
    private lateinit var sliderHome: SliderHome
    private lateinit var binding: ActivityJapripayBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJapripayBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        binding.header.setOnClickListener {
            toggleAccordion()
        }
        sliderHome = SliderHome(
            this@JapripayActivity,
            binding.viewPager,
            this
        )
        sliderHome.init()
        lifecycleScope.launch {
            val data = getMember()
            val member = data.getJSONObject("data")
            binding.name.text = member.getString("name")
            if(member.getString("image")== "null"){
                loadImage(
                    "${BuildConfig.HOST_URL}images/users.png",
                    binding.profileImage
                )
            }else{
                Glide
                    .with(this@JapripayActivity)
                    .load(member.getString("image"))
                    .into(binding.profileImage)
            }
        }
        binding.show.setOnClickListener {
            isShowBalance = !isShowBalance
            if(isShowBalance){
                lifecycleScope.launch {
                    val data = getMember()
                    val member = data.getJSONObject("data")
                    binding.balance.text = formatRupiah(member.getString("balance"))
                    binding.show.setImageResource(R.drawable.ic_show)
                }
            }else{
                binding.balance.text = "********"
                binding.show.setImageResource(R.drawable.ic_hide)
            }
        }
        binding.lnTopup.setOnClickListener {
            val intent = Intent(this, TopBarActivity::class.java)
            intent.putExtra("type", "topup")
            startActivity(intent)
        }
        binding.lnCard.setOnClickListener {
            val intent = Intent(this, TopBarActivity::class.java)
            intent.putExtra("type", "card")
            startActivity(intent)
        }
        binding.lnTransfer.setOnClickListener {
            val intent = Intent(this, TopBarActivity::class.java)
            intent.putExtra("type", "transfer")
            startActivity(intent)
        }
        binding.lnKeluarga.setOnClickListener {
            val intent = Intent(this, TopBarActivity::class.java)
            intent.putExtra("type", "keluarga")
            startActivity(intent)
        }
        binding.lnPascaPln.setOnClickListener {
            val intent = Intent(this, PascabayarActivity::class.java)
            intent.putExtra("type", "PLN PASCABAYAR")
            startActivity(intent)
        }
        binding.lnPascaPdam.setOnClickListener {
            val intent = Intent(this, PascabayarActivity::class.java)
            intent.putExtra("type", "PDAM")
            startActivity(intent)
        }
        binding.lnPascaBpjs.setOnClickListener {
            val intent = Intent(this, PascabayarActivity::class.java)
            intent.putExtra("type", "BPJS KESEHATAN")
            startActivity(intent)
        }
        binding.lnPascaInternet.setOnClickListener {
            val intent = Intent(this, PascabayarActivity::class.java)
            intent.putExtra("type", "INTERNET PASCABAYAR")
            startActivity(intent)
        }
        binding.lnPascaPbb.setOnClickListener {
            val intent = Intent(this, PascabayarActivity::class.java)
            intent.putExtra("type", "PBB")
            startActivity(intent)
        }
        binding.lnPascaGas.setOnClickListener {
            val intent = Intent(this, PascabayarActivity::class.java)
            intent.putExtra("type", "GAS NEGARA")
            startActivity(intent)
        }
        binding.lnPascaHp.setOnClickListener {
            val intent = Intent(this, PascabayarActivity::class.java)
            intent.putExtra("type", "HP PASCABAYAR")
            startActivity(intent)
        }
        binding.lnPascaTagihan.setOnClickListener {
            val intent = Intent(this, PascabayarActivity::class.java)
            intent.putExtra("type", "MULTIFINANCE")
            startActivity(intent)
        }
        newsAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemNewsBinding::inflate,
            bind = {binding,item->
                val fullUrl = item.getString("url")
                val uri = URI(fullUrl)
                loadImage(
                    item.getString("image"),
                    binding.image,
                    true)
                binding.date.text = formatIso(item.getString("created_at"))
                binding.title.text = item.getString("title")
                binding.description.text = item.getString("keterangan")
                binding.url.text = uri.host
            }
        )
        newsAdapter.onItemClick ={item, viewHolder ->
            val url = item.getString("url")+"?reff="+getCode()
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
        categoryAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemCategoryBinding::inflate,
            bind = {binding,item->
                binding.name.text = item.getString("name")
                isLoadings = true
                binding.listNews.apply {
                    layoutManager = LinearLayoutManager(
                        this@JapripayActivity,
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )
                    showShimmerAdapter()
                }
                lifecycleScope.launch {
                    val news = getNews(item.getString("code"))
                    newsAdapter.updateDataFromJsonArray(news)
                }
                isLoadings = false
                binding.listNews.visibility = GONE
                binding.listBerita.apply {
                    layoutManager = LinearLayoutManager(
                        this@JapripayActivity,
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )
                    adapter = newsAdapter
                }
            }
        )
        isLoadings = true
        binding.listCategory.apply {
            layoutManager = LinearLayoutManager(
                this@JapripayActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
            showShimmerAdapter()
        }
        lifecycleScope.launch {
            val data = getCategory()
            categoryAdapter.updateDataFromJsonArray(data)
        }
        isLoadings = false
        binding.listCategory.visibility = GONE
        binding.listKategori.apply {
            layoutManager = LinearLayoutManager(
                this@JapripayActivity,
                LinearLayoutManager.VERTICAL,
                false
            )
            adapter = categoryAdapter
        }
        binding.lnPulsa.setOnClickListener {
            val intent = Intent(this, PrabayarActivity::class.java)
            intent.putExtra("type", "pulsa")
            startActivity(intent)
        }
        binding.lnData.setOnClickListener {
            val intent = Intent(this, PrabayarActivity::class.java)
            intent.putExtra("type", "data")
            startActivity(intent)
        }
        binding.lnTokenPln.setOnClickListener {
            val intent = Intent(this, PrabayarActivity::class.java)
            intent.putExtra("type", "token")
            startActivity(intent)
        }
        binding.lnMoney.setOnClickListener {
            val intent = Intent(this, PrabayarActivity::class.java)
            intent.putExtra("type", "money")
            startActivity(intent)
        }
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val resultIntent = Intent()
                    resultIntent.putExtra("cart_updated", true)
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
            })
    }
    private fun toggleAccordion() {
        if (isExpanded) {
            collapse(binding.contentLayout)
            rotateArrow(binding.arrowIcon, 180f, 0f)
        } else {
            expand(binding.contentLayout)
            rotateArrow(binding.arrowIcon, 0f, 180f)
        }
        isExpanded = !isExpanded
    }
    override fun onStop() {
        sliderHome.stopAutoSlide()
        super.onStop()
    }
}