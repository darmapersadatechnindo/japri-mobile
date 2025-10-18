package com.versi05.japripay.home.fragment

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.messaging.FirebaseMessaging
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.auth.AuthActivity
import com.versi05.japripay.base.CommingSoonActivity
import com.versi05.japripay.chat.ChatActivity
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.ProductJapri.ownerProduct
import com.versi05.japripay.components.ProductUmum
import com.versi05.japripay.components.ProductUmum.loadNextGeneral
import com.versi05.japripay.components.ProductUmum.productGeneral
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentHomeBinding
import com.versi05.japripay.home.utils.SliderHome
import com.versi05.japripay.home.utils.SliderSayuran
import com.versi05.japripay.libs.SessionManager.getCode
import com.versi05.japripay.libs.SessionManager.isLogin
import com.versi05.japripay.rest.PrimaryServer.updateToken
import com.versi05.japripay.rest.PrimaryServer.countCart
import com.versi05.japripay.rest.PrimaryServer.getConfig
import com.versi05.japripay.rest.PrimaryServer.getMember
import com.versi05.japripay.rest.TransactionServer.cekTrx
import com.versi05.japripay.service.SupabaseUtils.updateFcm
import com.versi05.japripay.service.SupabaseUtils.upsertUser
import com.versi05.japripay.shop.PencarianActivity
import com.versi05.japripay.topbar.JapripayActivity
import com.versi05.japripay.topbar.PoinActivity
import com.versi05.japripay.shop.ShoppingChartActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private var userHasDragged = false
    private var isChecking = false

    private lateinit var sliderSayur: SliderSayuran
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentHomeBinding.inflate(inflater, container, false)
        val ctx = context ?: return binding.root

        binding.search.setOnClickListener {
            val intent = Intent(ctx, PencarianActivity::class.java)
            launcher.launch(intent)
            binding.search.clearFocus()
        }
        binding.search.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                val intent = Intent(ctx, PencarianActivity::class.java)
                launcher.launch(intent)
                binding.search.clearFocus()
            }
        }
        binding.scrollView.setOnScrollChangeListener { v: NestedScrollView, _, scrollY, _, _ ->
            val view = v.getChildAt(0)
            val threshold = 300 // px sebelum mentok bawah
            val atBottom = scrollY + v.height >= view.measuredHeight - threshold

            if (atBottom && !ProductUmum.isLoading && !ProductUmum.isLastPage) {
                lifecycleScope.launch {
                    ctx.loadNextGeneral(binding.shimmerRecyclerView, binding.listProduk)
                }
            }
        }
        binding.swipeRefresh.setOnRefreshListener {
            refreshSemua()
            
        }
        loadIcon()
        cekSessions()
        updateCount()
        sliderSayur = SliderSayuran(
            ctx,
            binding.sayuran,
            this
        )
        sliderSayur.init()
        ctx.let {


        }
        binding.listProduk.isNestedScrollingEnabled = false
        binding.listProduk.overScrollMode = View.OVER_SCROLL_NEVER
        binding.listProduk.setHasFixedSize(true)

        binding.listProduk.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrollStateChanged(rv: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) userHasDragged = true
            }

            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                // Hanya respon kalau user sudah drag dan memang scroll ke bawah
                if (!userHasDragged || dy <= 0) return

                val lm = rv.layoutManager as GridLayoutManager
                val visible = lm.childCount
                val total = lm.itemCount
                val first = lm.findFirstVisibleItemPosition()
                val minItemsBeforePaginate = 10
                if (total < minItemsBeforePaginate) return
                val nearEnd = visible + first >= total - 4
                if (nearEnd && !ProductUmum.isLoading && !ProductUmum.isLastPage && !isChecking) {
                    isChecking = true
                    lifecycleScope.launch {
                        try {
                            ctx.loadNextGeneral(binding.shimmerRecyclerView, binding.listProduk)
                        } finally {
                            // kecilkan delay kalau mau lebih responsif
                            delay(150)
                            isChecking = false
                        }
                    }
                }
            }
        })
        binding.listUnggulan.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) {
                    val lm = rv.layoutManager as GridLayoutManager
                    val visible = lm.childCount
                    val total = lm.itemCount
                    val first = lm.findFirstVisibleItemPosition()
                    if (visible + first >= total - 4) {
                        lifecycleScope.launch {
                            ctx.loadNextGeneral(
                                binding.shimmerRecyclerView,
                                binding.listProduk
                            )
                        }
                    }
                }
            }
        })

        return binding.root
    }
    private fun refreshSemua() {
        binding.swipeRefresh.isRefreshing = true

        lifecycleScope.launch {
            cekSessions()
            updateCount()
            loadIcon()
            delay(800)
            binding.swipeRefresh.isRefreshing = false
        }
    }

    fun cekSessions() {
        val ctx = context ?: return
        val isLoggedIn = ctx.isLogin()

        if (isLoggedIn) {
            lifecycleScope.launch {
                val ctx2 = context ?: return@launch
                val data = ctx2.getMember()
                val member = data.getJSONObject("data")
                upsertUser(
                    member.getString("code"),
                    member.getString("phone"),
                    member.getString("name")
                )
            }
        }

        binding.labelJapri.text = if (isLoggedIn) "Selamat Datang" else "Pasti Cashback"
        binding.labelJapri.setTextColor(
            ContextCompat.getColor(ctx, if (isLoggedIn) R.color.blue else R.color.gray)
        )

        binding.labelPoin.text = if (isLoggedIn) "Tukarkan Poin Mu" else "Claim sekarang"
        binding.labelPoin.setTextColor(
            ContextCompat.getColor(ctx, if (isLoggedIn) R.color.blue else R.color.gray)
        )

        fun openActivity(cls: Class<*>, intentConfig: (Intent.() -> Unit)? = null) {
            val intent = Intent(ctx, if (isLoggedIn) cls else AuthActivity::class.java)
            intentConfig?.invoke(intent)
            startActivity(intent)
        }

        binding.lnJapri.setOnClickListener {

        }

        binding.lnPoin.setOnClickListener {
            val intent = Intent(ctx, PoinActivity::class.java)
            launcher.launch(intent)
        }

        binding.shoppingCart.setOnClickListener {
            if (isLoggedIn) {
                lifecycleScope.launch {
                    val ctx2 = context ?: return@launch
                    val data = ctx2.getMember()
                    val member = data.getJSONObject("data")
                    upsertUser(
                        member.getString("code"),
                        member.getString("phone"),
                        member.getString("name")
                    )
                }
                val intent = Intent(ctx, ShoppingChartActivity::class.java)
                launcher.launch(intent)
            } else {
                openActivity(AuthActivity::class.java)
            }
        }

        binding.japriChat.setOnClickListener {
            openActivity(ChatActivity::class.java)
        }

        binding.lnPulsa.setOnClickListener {
            openActivity(JapripayActivity::class.java) {

            }
        }
        binding.lnVoucher.setOnClickListener {
            lifecycleScope.launch {
                val ctx2 = context ?: return@launch
                val data = ctx2.getConfig()
                var url = ""
                if (isLoggedIn) {
                    url = data.getString("advokat")+"?reff="+ctx2.getCode()
                } else {
                    url = data.getString("advokat")
                }
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }
        binding.lnOjeg.setOnClickListener {
            openActivity(CommingSoonActivity::class.java) {
            }
        }
        binding.lnJapriMall.setOnClickListener {
            lifecycleScope.launch {
                val ctx2 = context ?: return@launch
                val data = ctx2.getConfig()
                var url = ""
                if (isLoggedIn) {
                    url = data.getString("vila")+"?reff="+ctx2.getCode()
                } else {
                    url = data.getString("vila")
                }
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }
        binding.lnLainnya.setOnClickListener {
            lifecycleScope.launch {
                val ctx2 = context ?: return@launch
                val data = ctx2.getConfig()
                if (isLoggedIn) {
                    val json = ctx2.cekTrx()
                    if(json.getInt("code") == 200){
                        val url = data.getString("edu")+"?reff="+ctx2.getCode()
                        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                    }else{
                        ctx2.showToast(json.getString("message"),false)
                    }
                } else {
                    ctx2.showToast("Silahkan login terlebih dahulu",false)
                }

            }
        }
        if (isLoggedIn) {
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener {
                if (it.isSuccessful) {
                    Log.d("tokenFcm", it.result)
                    lifecycleScope.launch {
                        val ctx3 = context ?: return@launch
                        ctx3.updateToken(it.result)
                        updateFcm(it.result, ctx3.getCode())
                    }
                }
            }
        }
    }

    fun updateCount(){
        context?.ownerProduct(
            binding.shimmerUnggulan,
            binding.listUnggulan,
            this,
            launcher
        )

        context?.productGeneral(
            binding.shimmerRecyclerView,
            binding.listProduk,
            this,
            launcher,
        )
        lifecycleScope.launch {
            val ctx = context ?: return@launch
            val count = ctx.countCart()
            if(count.getInt("data") > 0){
                binding.countMessage.visibility = VISIBLE
                binding.countCart.visibility = VISIBLE
                binding.countCart.text = count.getInt("data").toString()
                binding.countMessage.background = null
            } else {
                binding.countCart.visibility = GONE
            }
        }

    }
    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("cart_updated", false) ?: false
                if (updated) {
                    cekSessions()
                    lifecycleScope.launch {
                        updateCount()
                    }
                }
            }
        }
    fun loadIcon(){
        context?.loadImage(
            "${BuildConfig.HOST_URL}images/lawyer.png",
            binding.imgVoucher
        )
        context?.loadImage(
            "${BuildConfig.HOST_URL}images/pulsa.png",
            binding.imgPulsa
        )
        context?.loadImage(
            "${BuildConfig.HOST_URL}images/education.png",
            binding.imgMore
        )
        context?.loadImage(

            "${BuildConfig.HOST_URL}images/villa.png",
            binding.imgMall
        )
        context?.loadImage(
            "${BuildConfig.HOST_URL}images/jekma.png",
            binding.imgJeck
        )
    }
    override fun onStop() {
        context?.let {
            sliderSayur.stopAutoSlide()
        }
        super.onStop()
    }


}
