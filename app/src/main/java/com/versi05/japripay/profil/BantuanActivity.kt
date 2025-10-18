package com.versi05.japripay.profil

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.databinding.ActivityBantuanBinding
import com.versi05.japripay.rest.PrimaryServer.getConfig
import kotlinx.coroutines.launch

class BantuanActivity : BaseActivity() {
    private lateinit var binding: ActivityBantuanBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBantuanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        binding.lnBack.setOnClickListener {
            finish()
        }
        lifecycleScope.launch {
            val config = getConfig()
            binding.cs.setOnClickListener {
                openWA(config.getString("wa_cs"))

            }
            binding.group.setOnClickListener {
                openUrl(config.getString("group_wa"))
            }
            binding.chanel.setOnClickListener {
                openUrl(config.getString("chanel"))
            }
        }
    }
    fun openWA(url: String?) {
        if (url == null) return
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW,
            "https://wa.me/$url".toUri())
        startActivity(intent)
    }
    fun openUrl(url: String?) {
        if (url == null) return
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW,
            url.toUri())
        startActivity(intent)
    }
}