package com.versi05.japripay.home

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.components.ProductJapri.loadNextJapri
import com.versi05.japripay.components.ProductJapri.ownerProduct
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.ActivityUpgradeBinding
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.PrimaryServer.getConfig
import kotlinx.coroutines.launch

class UpgradeActivity : BaseActivity() {
    private lateinit var binding: ActivityUpgradeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpgradeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.back.setOnClickListener {
            finish()
        }
        ownerProduct(
            binding.shimmerRecyclerView,
            binding.listProduct,
            this@UpgradeActivity,
            launcher,
        )
        binding.listProduct.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) {
                    val lm = rv.layoutManager as GridLayoutManager
                    val visible = lm.childCount
                    val total = lm.itemCount
                    val first = lm.findFirstVisibleItemPosition()
                    if (visible + first >= total - 4) {
                        lifecycleScope.launch {
                            loadNextJapri(
                                binding.shimmerRecyclerView,
                                binding.listProduct
                            )
                        }
                    }
                }
            }
        })
        binding.callCs.setOnClickListener {
            lifecycleScope.launch {
                val configs = getConfig()
                binding.callCs.setOnClickListener {
                    val nomorWa = configs.getString("wa_cs")
                    val pesan = "Halo admin, saya mau upgrade akun saya"
                    val url = "https://wa.me/$nomorWa?text=${Uri.encode(pesan)}"

                    try {
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.data = url.toUri()
                        startActivity(intent)
                    } catch (_: Exception) {
                        showToast("WhatsApp tidak ditemukan", false)
                    }
                }
            }
        }
    }
    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("cart_updated", false) ?: false
                if (updated) {
                    lifecycleScope.launch {

                    }
                }
            }
        }
}