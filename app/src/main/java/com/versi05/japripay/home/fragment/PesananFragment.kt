package com.versi05.japripay.home.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.auth.AuthActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.FragmentPesananBinding
import com.versi05.japripay.databinding.ListTransactionBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.invoice.InvoiceActivity
import com.versi05.japripay.libs.SessionManager.isLogin
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.TransactionServer.getTransaction
import com.versi05.japripay.shop.TrackingActivity
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject


class PesananFragment : Fragment() {
    private lateinit var binding: FragmentPesananBinding
    private lateinit var myContext: Context
    private lateinit var baseAdapter: BaseAdapter<ListTransactionBinding>
    private var cachedTransaction: JSONArray = JSONArray()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPesananBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.back.setOnClickListener {
            (requireActivity() as HomeActivity).navigateToHome()
        }
        baseAdapter = BaseAdapter(
            items = listOf(),
            inflate = ListTransactionBinding::inflate,
            bind = {bind,json->
                val shoppingChart = json.getJSONObject("shopping_cart")
                val cart = shoppingChart.getJSONArray("cart")
                val itemCart = JSONObject(cart.get(0).toString())
                val product = itemCart.getJSONArray("products")
                val itemProduct = JSONObject(product.get(0).toString())
                bind.seller.text = itemCart.getString("seller")
                myContext.loadImage(itemProduct.getString("images"),bind.images,
                    isCircleTop = false,
                    isCircle = true
                )
                bind.name.text = itemProduct.getString("product_name")
                bind.variant.text = itemProduct.getString("variant_name")
                bind.qty.text = itemProduct.getString("qty")
                bind.price.text = formatRupiah(itemProduct.getString("total"))
                if(json.getInt("pay") == 0){
                    val color = ContextCompat.getColor(myContext, R.color.red)
                    bind.status.setTextColor(color)
                    bind.status.text = "Belum Dibayar"
                }
                if(json.getInt("pay") == 1 && json.getInt("status") == 1){
                    val color = ContextCompat.getColor(myContext, R.color.gray)
                    bind.status.setTextColor(color)
                    bind.status.text = "Dikemas"
                }
                if(json.getInt("pay") == 1 && json.getInt("status") == 2){
                    val color = ContextCompat.getColor(myContext, R.color.gray)
                    bind.status.setTextColor(color)
                    bind.status.text = "Dikirim"
                    bind.lnResi.visibility = VISIBLE
                    bind.resi.text = json.getString("resi")
                }
                if(json.getInt("pay") == 1 && json.getInt("status") == 3){
                    val color = ContextCompat.getColor(myContext, R.color.blue)
                    bind.status.setTextColor(color)
                    bind.status.text = "Selesai"
                }
                if(json.getInt("pay") == 1 && json.getInt("status") ==4){
                    val color = ContextCompat.getColor(myContext, R.color.red)
                    bind.status.setTextColor(color)
                    bind.status.text = "Pengembalian"
                }
                if(json.getInt("pay") == 1 && json.getInt("status") == 5){
                    val color = ContextCompat.getColor(myContext, R.color.red)
                    bind.status.setTextColor(color)
                    bind.status.text = "Dibatalkan"
                }
            }
        )
        if(myContext.isLogin()){
            binding.lnLogin.visibility = View.GONE

            binding.tabLayout.apply {
                addTab(newTab().setText("Belum Bayar"))
                addTab(newTab().setText("Dikemas"))
                addTab(newTab().setText("Dikirim"))
                addTab(newTab().setText("Selesai"))
                addTab(newTab().setText("Pengembalian"))
                addTab(newTab().setText("Dibatalkan"))
                tabMode = TabLayout.MODE_SCROLLABLE
                addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                    override fun onTabSelected(tab: TabLayout.Tab?) {
                        tab?.position?.let { filterByTab(it) }
                    }

                    override fun onTabUnselected(tab: TabLayout.Tab?) {}
                    override fun onTabReselected(tab: TabLayout.Tab?) {}
                })
            }
        }else{
            binding.lnLogin.visibility = View.VISIBLE
            val imgUrl = BuildConfig.HOST_URL+"images/img_protect.png"
            myContext.loadImage(
                imgUrl,
                binding.imgProtected)
            binding.btnLogin.setOnClickListener {
                requireActivity().startActivity(Intent(myContext, AuthActivity::class.java))
            }
        }
        loadData()
        binding.listReport.apply {
            adapter = baseAdapter
            layoutManager = LinearLayoutManager(myContext)
        }
        baseAdapter.onItemClick = {json,holder ->
            if(json.getInt("pay") == 0){
                val intent = Intent(myContext, InvoiceActivity::class.java)
                intent.putExtra("type","payment")
                intent.putExtra("invoice",json.getString("invoice"))
                startActivity(intent)
            }
            if(json.getInt("pay") == 1 && json.getInt("status") == 2){
                val shoppingChart = json.getJSONObject("shopping_cart")
                val cart = shoppingChart.getJSONArray("cart")
                val itemCart = JSONObject(cart.get(0).toString())
                val product = itemCart.getJSONArray("products")
                val itemProduct = JSONObject(product.get(0).toString())

                val intent = Intent(myContext, TrackingActivity::class.java)
                intent.putExtra("resi",json.getString("resi"))
                intent.putExtra("kurir",json.getString("kurir"))
                intent.putExtra("code",json.getString("kurir_code"))
                intent.putExtra("image",itemProduct.getString("images"))
                startActivity(intent)
            }
        }
        return binding.root
    }
    fun loadData(){
        lifecycleScope.launch {
            myContext = context?: return@launch
            val response = myContext.getTransaction()
            Log.d("responsePesanan",response.toString())
            val json = response.getJSONArray("trx")
            cachedTransaction = json
            filterByTab(binding.tabLayout.selectedTabPosition)
        }
    }
    private fun filterByTab(position: Int) {
        val filtered = JSONArray()

        for (i in 0 until cachedTransaction.length()) {
            val item = cachedTransaction.getJSONObject(i)
            val pay = item.getInt("pay")
            val status = item.getInt("status")
            when (position) {
                0 -> if (pay == 0 && status == 0) filtered.put(item)           // Belum Bayar
                1 -> if (pay == 1 && status == 1) filtered.put(item)           // Dikemas
                2 -> if (pay == 1 && status == 2) filtered.put(item)           // Dikirim
                3 -> if (pay == 1 && status == 3) filtered.put(item)           // Selesai
                4 -> if (pay == 1 && status == 4) filtered.put(item)           // Pengembalian
                5 -> if (pay == 1 && status == 5) filtered.put(item)           // Dibatalkan
            }
        }
        Log.d("cekArray",filtered.toString())
        baseAdapter.updateDataFromJsonArray(filtered)
    }

}