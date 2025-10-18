package com.versi05.japripay.shop

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.FragmentCheckOutBinding
import com.versi05.japripay.databinding.ItemVariantBinding
import com.versi05.japripay.libs.TextUtils.formatNumber
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.PrimaryServer.productDetail
import com.versi05.japripay.rest.PrimaryServer.addCart
import com.versi05.japripay.rest.PrimaryServer.listCart
import kotlinx.coroutines.launch

class CheckOutFragment : BottomSheetDialogFragment() {
    private var productId: String? = null
    private var type: String? = null
    private var category: String? = null
    private lateinit var binding: FragmentCheckOutBinding
    private var qty = 1
    private var variantId = ""
    private var upgrade = 0
    var onItemClick: (() -> Unit)? = null
    private lateinit var myContext: Context
    private lateinit var variantAdapter: BaseAdapter<ItemVariantBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        productId = arguments?.getString("product")
        type = arguments?.getString("type")
        category = arguments?.getString("category")
    }

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCheckOutBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        variantAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemVariantBinding::inflate,
            bind = { binding, item ->
                binding.text.text = item.getString("variant_name")
            }
        )

        variantAdapter.updateBackground = { bind, isSelected ->
            if(isSelected){
                bind.text.setTextColor(
                    ContextCompat.getColor(
                        myContext,
                        R.color.blue
                    )
                )
                bind.text.setBackgroundResource(R.drawable.bg_outline)
            }else{
                bind.text.setTextColor(
                    ContextCompat.getColor(
                        myContext,
                        R.color.gray
                    )
                )
                bind.text.setBackgroundResource(R.drawable.bg_card)
            }
        }
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = myContext.productDetail(productId.toString())
            val product = data.getJSONObject("product")
            val image = data.getJSONArray("image")
            val variant = data.getJSONArray("variant")
            binding.name.text = product.getString("name")
            upgrade = product.getInt("upgrade")
            myContext.loadImage(
                image.getJSONObject(0).getString("url"),
                binding.images,
                isCircleTop = false,
                isCircle = true
            )
            if (product.getInt("min_price") == product.getInt("max_price")) {
                if (product.getInt("discount_percent") > 0) {
                    val normalPrices =
                        product.getInt("min_price") - ((product.getInt("min_price") * product.getInt(
                            "discount_percent"
                        )) / 100)
                    binding.price.text = formatRupiah(normalPrices.toString())
                } else {
                    binding.price.text = formatRupiah(product.getInt("min_price").toString())
                }
            } else {
                if (product.getInt("discount_percent") > 0) {
                    val minPrices =
                        product.getInt("min_price") - ((product.getInt("min_price") * product.getInt(
                            "discount_percent"
                        )) / 100)
                    val maxPrices =
                        product.getInt("max_price") - ((product.getInt("max_price") * product.getInt(
                            "max_price"
                        )) / 100)
                    binding.price.text =
                        formatRupiah("$minPrices - $maxPrices")
                } else {
                    binding.price.text =
                        formatRupiah(product.getString("min_price")) + " - " + formatNumber(
                            product.getString("max_price")
                        )
                }
            }
            if (variant.length() == 1) {
                binding.variant.visibility = VISIBLE
                binding.listVariant.visibility = GONE
                binding.variant.text = variant.getJSONObject(0).getString("variant_name")
                variantId = variant.getJSONObject(0).getString("id")
            } else {
                binding.variant.visibility = GONE
                binding.listVariant.visibility = VISIBLE
                variantAdapter.updateDataFromJsonArray(variant)
                binding.listVariant.apply {
                    adapter = variantAdapter
                    layoutManager = GridLayoutManager(
                        myContext,
                        3
                    )
                }
                variantAdapter.onItemClick = { item, position ->
                    binding.price.text = formatRupiah(item.getString("price"))
                    variantId = item.getString("id")
                }
            }
        }
        if (type == "pay") {
            binding.submit.text = "Beli Sekarang"
        } else {
            binding.submit.text = "Masukan Keranjang"
        }
        binding.qty.text = qty.toString()
        enableMinus()
        binding.minus.setOnClickListener {

            if (qty > 1) {
                qty--
                binding.qty.text = qty.toString()
                enableMinus()
            }
        }
        binding.plus.setOnClickListener {

            qty++
            binding.qty.text = qty.toString()
            enableMinus()
        }
        binding.submit.setOnClickListener {
            adCart()
        }
        return binding.root
    }
    fun adCart(){
        lifecycleScope.launch {
            val ctx = context ?: return@launch
            ctx.addCart(
                productId.toString(),
                variantId,
                qty.toString(),
                type.toString(),
                category.toString(),
                upgrade.toString()
            )
            onItemClick?.invoke()

            if (type == "pay") {
                val response = ctx.listCart()
                val data = response.getJSONArray("cart")
                if (isAdded) {
                    val intent = Intent(ctx, CheckOutActivity::class.java)
                    intent.putExtra("cart", data.toString())
                    startActivity(intent)
                }
            }

            if (isAdded) {
                dismiss()
            }
        }
    }
    fun enableMinus() {
        if (qty == 1) {
            binding.minus.isEnabled = false
            binding.minus.setTextColor(ContextCompat.getColor(myContext, R.color.gray))
        } else {
            binding.minus.isEnabled = true
            binding.minus.setTextColor(ContextCompat.getColor(myContext, R.color.red))
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

}