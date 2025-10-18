package com.versi05.japripay.components

import android.content.Context
import android.content.Intent
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StrikethroughSpan
import android.util.Log
import android.view.View
import android.widget.RelativeLayout
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mikelau.shimmerrecyclerviewx.ShimmerRecyclerViewX
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ItemProductBinding
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.PrimaryServer.getProduct
import com.versi05.japripay.rest.PrimaryServer.getUpgrade
import com.versi05.japripay.shop.ProductActivity
import kotlinx.coroutines.launch

object ProductUmum {
    var currentPage: Int = 1
    var isLastPage: Boolean = false
    var isLoading: Boolean = false
    private lateinit var adapter : BaseAdapter<ItemProductBinding>

    fun Context.productGeneral(
        shimmer: ShimmerRecyclerViewX,
        list: RecyclerView,
        lifecycleOwner: LifecycleOwner,
        launcher: ActivityResultLauncher<Intent>,
    ) {
        adapter = createAdapter(launcher)
        lifecycleOwner.lifecycleScope.launch {
            loadProducts(shimmer, list, currentPage, append = false)
        }
    }

    private fun Context.createAdapter(
        launcher: ActivityResultLauncher<Intent>
    ): BaseAdapter<ItemProductBinding> {
        return BaseAdapter(
            items = listOf(),
            inflate = ItemProductBinding::inflate,
            bind = { binding, item ->
                val discount = item.optInt("discount_percent", 0)
                val minPrice = item.optInt("min_price", 0)

                if (discount <= 0) {
                    binding.discount.visibility = View.GONE
                    binding.normalPrice.visibility = View.GONE
                    binding.price.text = formatRupiah(minPrice.toString())
                } else {
                    binding.discount.visibility = View.VISIBLE
                    binding.normalPrice.visibility = View.VISIBLE
                    val finalPrice = minPrice - ((minPrice * discount) / 100)
                    binding.discount.text = "$discount%"
                    val strike = SpannableString(formatRupiah(minPrice.toString())).apply {
                        setSpan(StrikethroughSpan(), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    binding.normalPrice.text = strike
                    binding.price.text = formatRupiah(finalPrice.toString())
                }

                binding.ratting.text = item.optString("avg_rating", "0")
                binding.title.text = item.optString("name", "")
                val kabupaten = item.optString("kabupaten", "")
                    .replace("KABUPATEN ", "", true)
                    .replace("KOTA ", "", true)
                    .lowercase()
                    .split(" ")
                    .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                    .trim()
                binding.kabupaten.text = kabupaten

                loadImage(item.getString("thumbnail"),  binding.images, true)
                binding.stok.text = item.optString("category", "")
            },
            filterPredicate = null
        ).also { adp ->
            adp.onItemClick = { json, _ ->
                val intent = Intent(this, ProductActivity::class.java)
                intent.putExtra("id", json.getString("id"))
                safeLaunch(launcher, intent)
            }
        }
    }
    private fun prepareFirstPageUI(shimmer: ShimmerRecyclerViewX, list: RecyclerView, lnKosong: RelativeLayout?) {
        shimmer.apply {
            layoutManager = GridLayoutManager(context, 2)
            showShimmerAdapter()
            visibility = View.VISIBLE
        }
        list.visibility = View.GONE
        lnKosong?.visibility = View.GONE
    }

    private fun bindList(list: RecyclerView, adapter: RecyclerView.Adapter<*>) {
        if (list.layoutManager == null) list.layoutManager = GridLayoutManager(list.context, 2)
        if (list.adapter == null) list.adapter = adapter
    }
    private suspend fun Context.loadProducts(
        shimmer: ShimmerRecyclerViewX, list: RecyclerView,
        page: Int, append: Boolean
    ) {
        if (!append) prepareFirstPageUI(shimmer, list, null)
        isLoading = true
        try {
            val res = getProduct(page.toString())
            Log.d("storeProducts", "storeProducts: $res")
            val items = res.getJSONObject("data").getJSONArray("items")
            if (!append) {
                adapter.updateDataFromJsonArray(items)  // Set data awal jika bukan append
            } else {
                adapter.addDataFromJsonArray(items)  // Tambahkan data jika append
            }
            if (items.length() < 10) isLastPage = true
            bindList(list, adapter)
        } finally {
            isLoading = false
            shimmer.visibility = View.GONE
            list.visibility = View.VISIBLE
        }
    }

    suspend fun Context.loadNextGeneral(
        shimmer: ShimmerRecyclerViewX,
        list: RecyclerView,
    ) {
        if (isLoading || isLastPage) return  // Cek jika sedang loading atau sudah di halaman terakhir
        isLoading = true
        ProductStore.currentPage++  // Increment currentPage sebelum memuat data berikutnya
        loadProducts(shimmer, list, ProductStore.currentPage, append = true)  // Set append = true untuk menambahkan data
    }

    private fun Context.safeLaunch(launcher: ActivityResultLauncher<Intent>, intent: Intent) {
        try { launcher.launch(intent) } catch (_: IllegalStateException) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(intent)
        }
    }
}