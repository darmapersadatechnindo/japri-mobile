package com.versi05.japripay.shop

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ActivityShoppingChartBinding
import com.versi05.japripay.databinding.ItemCartBinding
import com.versi05.japripay.databinding.ListCartBinding
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.PrimaryServer.listCart
import com.versi05.japripay.rest.PrimaryServer.updateCart
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.times
import kotlin.toString

class ShoppingChartActivity : BaseActivity() {
    private lateinit var binding : ActivityShoppingChartBinding
    private lateinit var baseAdapter : BaseAdapter<ListCartBinding>
    private lateinit var itemAdapter : BaseAdapter<ItemCartBinding>
    private var data = JSONArray()
    var subtotal = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShoppingChartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.back.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("cart_updated", true)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
        itemAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemCartBinding::inflate,
            bind = { binding, item ->
                binding.name.text = item.getString("product_name")
                binding.price.text = formatRupiah(item.getString("price"))
                binding.qty.text = item.getString("qty")
                val images = item.getString("images")
                loadImage(
                    images,
                    binding.images,
                    isCircleTop = false,
                    isCircle = true
                )
                binding.variant.text = item.getString("variant_name")
                binding.qty.text = item.getString("qty")
                binding.minus.setOnClickListener {
                    val newQTY = item.getInt("qty") - 1
                    subtotal = newQTY * item.getInt("price")
                    binding.qty.text = newQTY.toString()
                    lifecycleScope.launch {
                        updateCart(
                            item.getString("invoice"),
                            "minus")
                        loadData()
                    }
                }
                binding.plus.setOnClickListener {
                    val newQTY = item.getInt("qty") + 1
                    subtotal = newQTY * item.getInt("price")
                    binding.qty.text = newQTY.toString()
                    lifecycleScope.launch {
                        updateCart(
                            item.getString("invoice"),
                            "plus")
                        loadData()
                    }
                }
            }
        )
        baseAdapter = BaseAdapter(
            items = listOf(),
            inflate = ListCartBinding::inflate,
            bind = { bindSeller, sellerObj ->

                bindSeller.name.text = sellerObj.getString("seller")
                loadImage(

                    sellerObj.getString("seller_image"),
                    bindSeller.images,
                    false
                )

                val kabupaten = sellerObj.getString("seller_address")
                    .replace("KABUPATEN ", "", true)
                    .replace("KOTA ", "", true)
                    .lowercase()
                    .split(" ")
                    .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                bindSeller.kabpuaten.text = kabupaten

                val subtotalSeller = sellerObj.optString("subtotal","0").toInt()
                bindSeller.subtotal.text = formatRupiah(subtotalSeller.toString())

                val productsArray = sellerObj.getJSONArray("products")

                // Adapter BARU untuk seller ini
                val productAdapter = BaseAdapter(
                    items = (0 until productsArray.length()).map { productsArray.getJSONObject(it) },
                    inflate = ItemCartBinding::inflate,
                    bind = { itemBinding, productObj ->
                        bindCartItem(productObj, itemBinding, sellerObj)
                    }
                )

                bindSeller.listItem.apply {
                    layoutManager = LinearLayoutManager(this@ShoppingChartActivity)
                    adapter = productAdapter
                    setRecycledViewPool(RecyclerView.RecycledViewPool()) // optional
                }
            }
        )
        loadData()
        binding.buy.setOnClickListener {
            val intent = Intent(this, CheckOutActivity::class.java)
            intent.putExtra("cart", data.toString())
            startActivity(intent)
        }
    }
    fun loadData(){
        lifecycleScope.launch {
            val response = listCart()
            data = response.getJSONArray("cart")
            Log.d("listCart", response.toString())
            if(data.length() > 0){
                binding.lnKosong.visibility = View.GONE
                binding.listCart.visibility = View.VISIBLE
                binding.bottom.visibility = View.VISIBLE
            }else{
                binding.lnKosong.visibility = View.VISIBLE
                binding.listCart.visibility = View.GONE
                binding.bottom.visibility = View.GONE
            }
            baseAdapter.updateDataFromJsonArray(data)
            binding.listCart.apply {
                adapter = baseAdapter
                layoutManager = LinearLayoutManager(this@ShoppingChartActivity)
            }
            var grandTotal = 0
            for (i in 0 until data.length()) {
                val sellerObj = data.getJSONObject(i)
                grandTotal += sellerObj.getInt("subtotal")
            }
            binding.total.text = formatRupiah(grandTotal.toString())
        }
    }
    private fun bindCartItem(
        productObj: JSONObject,
        binding: ItemCartBinding,
        sellerObj: JSONObject
    ) {
        binding.name.text = productObj.getString("product_name")
        binding.variant.text = productObj.getString("variant_name")
        val price = productObj.getInt("price")
        val qty = productObj.getInt("qty")
        binding.price.text = formatRupiah(price.toString())
        binding.qty.text = qty.toString()
        val img = productObj.getString("images")
        loadImage(img, binding.images, isCircleTop = false, isCircle = true)

        binding.minus.setOnClickListener {
            val newQty = productObj.getInt("qty") - 1
            productObj.put("qty", newQty)
            productObj.put("total", newQty * price)
            lifecycleScope.launch {
                updateCart(productObj.getString("invoice"), "minus")
                loadData()
            }
        }
        binding.plus.setOnClickListener {
            val newQty = productObj.getInt("qty") + 1
            productObj.put("qty", newQty)
            productObj.put("total", newQty * price)
            lifecycleScope.launch {
                updateCart(productObj.getString("invoice"), "plus")
                loadData()
            }
        }
    }

}