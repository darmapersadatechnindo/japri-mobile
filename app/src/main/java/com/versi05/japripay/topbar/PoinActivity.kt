package com.versi05.japripay.topbar

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.VISIBLE
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.tabs.TabLayout
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ActivityPoinBinding
import com.versi05.japripay.databinding.ItemTopupBinding
import com.versi05.japripay.databinding.ItemVoucherBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.libs.TextUtils.formatIso
import com.versi05.japripay.libs.TextUtils.formatNumber
import com.versi05.japripay.rest.PrimaryServer.getConfig
import com.versi05.japripay.rest.PrimaryServer.getMember
import com.versi05.japripay.rest.PrimaryServer.listBonus
import com.versi05.japripay.rest.PrimaryServer.listVoucher
import kotlinx.coroutines.launch
import org.json.JSONArray

class PoinActivity : BaseActivity() {
    private lateinit var binding: ActivityPoinBinding
    var isShowBalance = false
    private lateinit var voucherAdapter: BaseAdapter<ItemVoucherBinding>
    private lateinit var pointAdapter: BaseAdapter<ItemTopupBinding>
    private var listBonus: JSONArray? = null
    var bonus = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPoinBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        binding.tabLayout.apply {
            addTab(newTab().setText("Riwayat Poin"))
            addTab(newTab().setText("Voucher"))

            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    when (tab?.position) {
                        0 -> {
                            loadBonus()
                        }
                        1 -> {
                            loadVoucher()
                        }
                    }
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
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
        lifecycleScope.launch {
            val data = getMember()
            val member = data.getJSONObject("data")
            binding.name.text = member.getString("name")
            bonus = member.getInt("bonus")
            if(member.getString("image") == "null"){
                loadImage(
                    "${BuildConfig.HOST_URL}images/users.png",
                    binding.profileImage
                )
            }else{
                Glide
                    .with(this@PoinActivity)
                    .load(member.getString("image"))
                    .into(binding.profileImage)
            }
            val conf = getConfig()
            val point = listBonus()
            listBonus = point.getJSONArray("bonus")
            binding.bonusPending.text = formatNumber(point.getString("pending"))
            binding.bonusUsed.text = formatNumber(point.getString("used"))
            binding.bonusAvailable.text = formatNumber(point.getString("available"))
            if(conf.getInt("min_bonus") <= point.getInt("available")){
                binding.claim.visibility = VISIBLE
            }
            loadBonus()
        }
        binding.show.setOnClickListener {
            isShowBalance = !isShowBalance
            if(isShowBalance){
                lifecycleScope.launch {
                    val data = getMember()
                    val member = data.getJSONObject("data")
                    bonus = member.getInt("bonus")
                    binding.balance.text = formatNumber(member.getString("bonus"))
                    binding.show.setImageResource(R.drawable.ic_show)
                }
            }else{
                binding.balance.text = "********"
                binding.show.setImageResource(R.drawable.ic_hide)
            }
        }
        voucherAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemVoucherBinding::inflate,
            bind = {binding,iten->
                binding.title.text = iten.getString("name")
                binding.keterangan.text = iten.getString("descryotion")
                binding.price.text = formatNumber(iten.getString("price"))
                if(bonus >= iten.getString("price").toInt()){
                    binding.btnBuy.isEnabled = true
                    binding.btnBuy.apply {
                        background = ContextCompat.getDrawable(context,R.drawable.btn_gradient)
                        setTextColor(getColor(R.color.white))
                    }
                }

            }
        )
        pointAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemTopupBinding::inflate,
            bind = { binding, item ->
                if(item.getInt("status") == 0){
                    binding.status.text = "Pending"
                    binding.status.setTextColor(ContextCompat.getColor(this,R.color.orange))
                }else if(item.getInt("status") == 1){
                    binding.status.text = "Berhasil"
                    binding.status.setTextColor(ContextCompat.getColor(this,R.color.green))
                }else{
                    binding.status.text = "Gagal"
                    binding.status.setTextColor(ContextCompat.getColor(this,R.color.red))
                }
                binding.tanggal.text = formatIso(item.getString("created_at"))
                binding.bank.text = item.getString("keterangan")
                binding.amount.text = formatNumber(item.getString("amount"))
            }
        )
    }
    fun loadBonus(){
        if(listBonus != null && listBonus!!.length() > 0){
            binding.listData.visibility = View.VISIBLE
            binding.lnEmpty.visibility = View.GONE
            pointAdapter.updateDataFromJsonArray(listBonus!!)
            binding.listData.apply {
                adapter = pointAdapter
                layoutManager = LinearLayoutManager(this@PoinActivity)
            }
        }else{
            binding.listData.visibility = View.GONE
            binding.lnEmpty.visibility = View.VISIBLE
            binding.titleEmpty.text = "Kamu belum punya poin nich"
            binding.descEmpty.text = "Yuk Transaksi untuk mendapatkan bonus poin mu"
        }
    }
    fun loadVoucher(){
        lifecycleScope.launch {
                val data = listVoucher()
                if(data.length() > 0){
                    binding.titleEmpty.visibility = View.GONE
                    binding.listData.visibility = View.VISIBLE
                    binding.lnEmpty.visibility = View.GONE
                    voucherAdapter.updateDataFromJsonArray(data)
                    binding.listData.apply {
                        adapter = voucherAdapter
                        layoutManager = LinearLayoutManager(this@PoinActivity)
                    }
                }else{
                    binding.listData.visibility = View.GONE
                    binding.lnEmpty.visibility = View.VISIBLE
                    binding.titleEmpty.text = "Voucher nya belum tersedia"
                    binding.descEmpty.text = "Update Halaman ini nanti ya"
                }
        }
    }
}