package com.versi05.japripay.shop

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View.GONE
import android.view.View.VISIBLE
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.ActivityCheckOutBinding
import com.versi05.japripay.databinding.ItemCheckoutBinding
import com.versi05.japripay.databinding.ListCheckoutBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.invoice.InvoiceActivity
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.PrimaryServer.getMember
import com.versi05.japripay.rest.TransactionServer.sendCheckOut
import com.versi05.japripay.shop.fragment.BankFragment
import com.versi05.japripay.shop.fragment.OngkirFragment
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.toString

class CheckOutActivity : BaseActivity() {
    private lateinit var binding: ActivityCheckOutBinding
    private lateinit var listAdapter: BaseAdapter<ListCheckoutBinding>
    private lateinit var itemAdapter: BaseAdapter<ItemCheckoutBinding>
    private var ongkir = 0
    private var upgrade = 0
    private var destination = ""
    private var origin = ""
    private var grandTotal = 0
    private var total = 0
    private var dataChart = JSONArray()
    var hasKurir = false

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckOutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.back.setOnClickListener {
            finish()
        }
        lifecycleScope.launch {
            val user = getMember()
            val address = user.getJSONArray("address")
            val name = address.getJSONObject(0).getString("name")
            val provinsi = capitalizeWords(address.getJSONObject(0).getString("provinsi"))
            val kabupaten = capitalizeWords(address.getJSONObject(0).getString("kabupaten"))
            val kecamatan = capitalizeWords(address.getJSONObject(0).getString("kecamatan"))
            val kelurahan = capitalizeWords(address.getJSONObject(0).getString("kelurahan"))
            val alamat = capitalizeWords(address.getJSONObject(0).getString("alamat"))
            val kodePos = address.getJSONObject(0).getString("kodePos")
            destination = kodePos
            val alamatLengkap =
                "$alamat, Kel. $kelurahan, Kec. $kecamatan, $kabupaten, $provinsi ${kodePos}"
            binding.namaAlamat.text = name
            binding.alamat.text = alamatLengkap
        }
        dataChart = JSONArray(intent.getStringExtra("cart").toString())

        itemAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemCheckoutBinding::inflate,
            bind = { binding, item ->
                binding.name.text = item.getString("product_name")
                binding.price.text = formatRupiah(item.getString("price"))
                binding.qty.text = "${item.getString("qty")} @"
                val images = item.getString("images")
                loadImage(
                    images,
                    binding.images,
                    isCircleTop = false,
                    isCircle = true
                )
                binding.variant.text = item.getString("variant_name")
                binding.qty.text = item.getString("qty")
            }
        )
        listAdapter = BaseAdapter(
            items = listOf(),
            inflate = ListCheckoutBinding::inflate,
            bind = { bindSeller, sellerObj ->
                bindSeller.name.text = sellerObj.getString("seller")
                origin = sellerObj.getString("seller_origin")
                val productsArray = sellerObj.getJSONArray("products")
                val productAdapter = BaseAdapter(
                    items = (0 until productsArray.length()).map { productsArray.getJSONObject(it) },
                    inflate = ItemCheckoutBinding::inflate,
                    bind = { itemBinding, productObj ->
                        bindCartItem(productObj, itemBinding, sellerObj)
                        if (upgrade > 0) {
                            bindSeller.lnOngkir.visibility = GONE
                        }
                    }
                )

                bindSeller.listItem.apply {
                    layoutManager = LinearLayoutManager(this@CheckOutActivity)
                    adapter = productAdapter
                    setRecycledViewPool(RecyclerView.RecycledViewPool()) // optional
                }

            }
        )
        listAdapter.updateDataFromJsonArray(dataChart)
        binding.listCart.apply {
            adapter = listAdapter
            layoutManager = LinearLayoutManager(this@CheckOutActivity)
        }

        for (i in 0 until dataChart.length()) {
            val sellerObj = dataChart.getJSONObject(i)
            grandTotal += sellerObj.getInt("subtotal")
        }
        total = grandTotal + ongkir

        listAdapter.onItemClick = { json, holder ->
            holder.binding.lnOngkir.setOnClickListener {
                val sellerOrigin = json.getString("seller_origin")
                val dialog = OngkirFragment()
                dialog.onItemClick = { json ->
                    val obj = JSONObject()
                    obj.put("kurir", json)
                    dataChart.put(obj)
                    hasKurir = true
                    ongkir += json.getInt("tarif")
                    binding.ongkir.text = formatRupiah(ongkir.toString())
                    loadImage(json.getString("logo"), holder.binding.iconKurir)
                    holder.binding.kurir.text = json.getString("layanan")
                    holder.binding.biaya.visibility = VISIBLE
                    holder.binding.biaya.text = formatRupiah(ongkir.toString())
                    total = grandTotal + ongkir
                    showTotal()
                }
                val bundle = Bundle()
                bundle.putString("origin", sellerOrigin)
                bundle.putString("destination", destination)
                dialog.arguments = bundle
                dialog.show(supportFragmentManager, "OngkirDialog")
            }
        }

        binding.lnBank.setOnClickListener {
            if (upgrade == 0) {
                if (hasKurir) {
                    val dialog = BankFragment()
                    dialog.onItemClick = { json ->
                        val obj = JSONObject()
                        obj.put("bank", json)
                        dataChart.put(obj)
                        if(json.getString("code") == "jpay"){
                            val drawable = ContextCompat.getDrawable(this@CheckOutActivity, R.drawable.icon)
                            binding.iconBank.setImageDrawable(drawable)
                        }else{
                            loadImage(json.getString("icon"), binding.iconBank)
                        }
                        binding.jenis.text = json.getString("bank")
                    }
                    val bundle = Bundle()
                    bundle.putString("total", total.toString())
                    dialog.arguments = bundle
                    dialog.show(supportFragmentManager, "BankDialog")
                } else {
                    showToast("Silahkan pilih jenis pengiriman", false)
                }
            } else {
                val dialog = BankFragment()
                dialog.onItemClick = { json ->
                    val obj = JSONObject()
                    obj.put("bank", json)
                    dataChart.put(obj)
                    loadImage(json.getString("icon"), binding.iconBank)
                    binding.jenis.text = json.getString("bank")
                }
                val bundle = Bundle()
                bundle.putString("total", total.toString())
                dialog.arguments = bundle
                dialog.show(supportFragmentManager, "BankDialog")
            }
        }
        binding.buy.setOnClickListener {
            Log.d("payloadCheckout", dataChart.toString())
            var bankObject: JSONObject? = null
            for (i in 0 until dataChart.length()) {
                val obj = dataChart.getJSONObject(i)
                if (obj.has("bank")) {   // <-- cek apakah ada key bank
                    bankObject = obj.getJSONObject("bank")
                    break
                }
            }
            if (bankObject != null) {
                lifecycleScope.launch {
                    binding.buy.apply {
                        isEnabled = false
                        background = ContextCompat.getDrawable(this@CheckOutActivity,R.drawable.btn_pink)
                        setTextColor(ContextCompat.getColor(this@CheckOutActivity,R.color.red))
                    }
                    val response = sendCheckOut(dataChart)
                    if(response.getInt("code") == 200){
                        showToast("Pembelian berhasil dilakukan",true)
                        val data = response.getJSONObject("data")
                        if(data.getBoolean("payment")){
                            startActivity(Intent(this@CheckOutActivity, HomeActivity::class.java))
                        }else{
                            val intent = Intent(this@CheckOutActivity, InvoiceActivity::class.java)
                            intent.putExtra("type","payment")
                            intent.putExtra("invoice",data.getString("invoice"))
                            startActivity(intent)
                        }
                    }
                    binding.buy.apply {
                        isEnabled = true
                        background = ContextCompat.getDrawable(this@CheckOutActivity,R.drawable.btn_gradient)
                        setTextColor(ContextCompat.getColor(this@CheckOutActivity,R.color.white))
                    }
                }
            }else{
                showToast("Silahkan pilih bank terlebih dahulu",false)
            }

        }
        showTotal()
    }

    @SuppressLint("SetTextI18n")
    private fun bindCartItem(
        productObj: JSONObject,
        binding: ItemCheckoutBinding,
        sellerObj: JSONObject
    ) {
        binding.name.text = productObj.getString("product_name")
        binding.variant.text = productObj.getString("variant_name")
        val price = productObj.getInt("price")
        val qty = productObj.getInt("qty")
        binding.price.text = formatRupiah(price.toString())
        binding.qty.text = "${qty} @"
        val img = productObj.getString("images")
        loadImage(img, binding.images, isCircleTop = false, isCircle = true)
        upgrade += productObj.getInt("upgrade")
    }

    fun capitalizeWords(input: String): String {
        return input
            .lowercase()
            .split("\\s+".toRegex())
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLetter()) it.uppercaseChar() else it }
            }
    }
    fun showTotal(){
        binding.subtotal.text = formatRupiah(grandTotal.toString())
        binding.ongkir.text = formatRupiah(ongkir.toString())
        binding.jumlah.text = formatRupiah(total.toString())
        binding.total.text = formatRupiah(total.toString())
    }

}