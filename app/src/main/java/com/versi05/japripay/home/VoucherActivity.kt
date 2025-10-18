package com.versi05.japripay.home

import android.content.Intent
import android.os.Bundle
import android.view.View.GONE
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.databinding.ActivityVoucherBinding
import com.versi05.japripay.databinding.ItemVoucherBinding
import com.versi05.japripay.libs.TextUtils.formatNumber
import com.versi05.japripay.rest.PrimaryServer.listVoucher
import kotlinx.coroutines.launch

class VoucherActivity : BaseActivity() {
    private lateinit var binding: ActivityVoucherBinding
    private lateinit var voucherAdapter: BaseAdapter<ItemVoucherBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVoucherBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.lnBack.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("cart_updated", true)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
        voucherAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemVoucherBinding::inflate,
            bind = {binding,iten->
                binding.title.text = iten.getString("name")
                binding.keterangan.text = iten.getString("descryotion")
                binding.price.text = formatNumber(iten.getString("price"))
                binding.btnBuy.visibility = GONE

            }
        )
        lifecycleScope.launch {
            val data = listVoucher()
            if(data.length() > 0){
                voucherAdapter.updateDataFromJsonArray(data)
                binding.listVoucher.apply {
                    adapter = voucherAdapter
                    layoutManager = LinearLayoutManager(this@VoucherActivity)
                }
            }
        }
    }
}