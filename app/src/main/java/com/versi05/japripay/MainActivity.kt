package com.versi05.japripay

import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.chat.ViewChatActivity
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.SliderOpening
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.ActivityMainBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.invoice.InvoiceActivity
import com.versi05.japripay.libs.PermissionUtils.arePermissionsGranted
import com.versi05.japripay.libs.PermissionUtils.requestAllPermissions
import com.versi05.japripay.libs.SessionManager.isFirstInstall
import com.versi05.japripay.libs.SessionManager.setBaseUrl
import com.versi05.japripay.libs.SessionManager.setFirstInstall
import org.json.JSONObject
import androidx.core.net.toUri

@Suppress("DEPRECATION")
class MainActivity : BaseActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sliderOpening: SliderOpening
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        sliderOpening = SliderOpening(
            this,
            binding.viewPager,
            binding.dotsIndicator,
            this)
        if(arePermissionsGranted(this)){
            cekSession()
        }else{
            requestAllPermissions(this)
        }
        if (intent.extras != null) {
            Log.d("cekIntent", "Received intent data: ${intent.extras?.toString()}")

            val category = intent.extras?.getString("category")
            if (category == "new_chat") {
                val rawData = intent.extras?.get("data")
                val json = JSONObject(rawData.toString())
                val sender = json.getJSONObject("sender")
                val chat = json.getJSONObject("chat")

                val intentChat = Intent(this, ViewChatActivity::class.java)
                intentChat.putExtra("roomId", chat.getString("room_id"))
                intentChat.putExtra("name", sender.getString("name"))
                intentChat.putExtra("image", sender.getString("image"))
                intentChat.putExtra("code", sender.getString("code"))
                startActivity(intentChat)
                finish()
            } else {
                val link = intent.extras?.getString("link")
                link?.let {
                    val uri = it.toUri()
                    if (uri.scheme == "japriapp" && uri.host == "topup") {
                        val invoice = uri.getQueryParameter("invoice")
                        val type = uri.getQueryParameter("type")
                        val intentTopup = Intent(this, InvoiceActivity::class.java).apply {
                            putExtra("invoice", invoice)
                            putExtra("type", type)
                        }
                        startActivity(intentTopup)
                        finish()
                    }
                    if (uri.scheme == "japriapp" && uri.host == "order") {
                        val invoice = uri.getQueryParameter("invoice")
                        val type = uri.getQueryParameter("type")
                        val intentTopup = Intent(this, InvoiceActivity::class.java).apply {
                            putExtra("invoice", invoice)
                            putExtra("type", type)
                        }
                        startActivity(intentTopup)
                        finish()
                    }
                }
            }
        }
    }
    fun cekSession(){
        setBaseUrl("https://apiv21.japrime.id/api/")
        if(!isFirstInstall()){
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }
        loadImage(
            "${BuildConfig.HOST_URL}images/iso.png",
            binding.imageIso)
        loadImage(
            "${BuildConfig.HOST_URL}images/kominfo.png",
            binding.kominfo
        )
        sliderOpening.init()
        binding.start.setOnClickListener {
            sliderOpening.stopAutoSlide()
            setFirstInstall(false)
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            if (arePermissionsGranted(this)) {
                cekSession()
            } else {
                showToast(
                    "Mohon izinkan semua akses",
                    false
                )
            }
        }
    }
}