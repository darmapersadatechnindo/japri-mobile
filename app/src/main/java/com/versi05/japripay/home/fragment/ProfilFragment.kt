package com.versi05.japripay.home.fragment

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.auth.AuthActivity
import com.versi05.japripay.base.CommingSoonActivity
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentProfilBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.libs.BiometricHelper
import com.versi05.japripay.libs.CacheUtils
import com.versi05.japripay.libs.CacheUtils.humanize
import com.versi05.japripay.libs.SessionManager.clearSession
import com.versi05.japripay.libs.SessionManager.getCode
import com.versi05.japripay.libs.SessionManager.isLogin
import com.versi05.japripay.profil.BantuanActivity
import com.versi05.japripay.profil.EditProfilActivity
import com.versi05.japripay.profil.WebsiteActivity
import com.versi05.japripay.rest.PrimaryServer.getConfig
import com.versi05.japripay.rest.PrimaryServer.getMember
import com.versi05.japripay.rest.PrimaryServer.getUpline
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject


class ProfilFragment : Fragment() {
    private lateinit var binding: FragmentProfilBinding
    private var json = JSONObject()
    private lateinit var myContext : Context

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfilBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val conf = myContext.getConfig()
            json = conf
        }
        if (myContext.isLogin()) {
            binding.lnBiometrik.visibility = View.VISIBLE
            binding.btnLogin.visibility = View.GONE
            binding.btnLogout.visibility = View.VISIBLE
            binding.btnLogout.setOnClickListener {
                myContext.clearSession()
                myContext.showToast("Berhasil Logout", true)
                (requireActivity() as HomeActivity).navigateToHome()
            }
            loadData()
        } else {
            binding.btnLogout.visibility = View.GONE
            binding.btnLogin.visibility = View.VISIBLE
            binding.btnLogin.setOnClickListener {
                startActivity(Intent(context, AuthActivity::class.java))
            }
            binding.editProfil.setOnClickListener {
                myContext.showToast(
                    "Silahkan login terlebih dahulu",
                    false
                )
            }
            binding.keuangan.setOnClickListener {
                myContext.showToast("Silahkan login terlebih dahulu", false)
            }
            binding.callSponsor.setOnClickListener {
                myContext.showToast("Silahkan login terlebih dahulu", false)
            }
        }
        binding.pusatBantuan.setOnClickListener {
            startActivity(Intent(myContext, BantuanActivity::class.java))
        }
        binding.kebijakanPrivasi.setOnClickListener {
            val intent = Intent(myContext, WebsiteActivity::class.java)
            intent.putExtra("url", json.getString("privacy"))
            intent.putExtra("title", "Kebijakan Privasi")
            startActivity(intent)
        }
        binding.term.setOnClickListener {
            val intent = Intent(myContext, WebsiteActivity::class.java)
            intent.putExtra("url", json.getString("term"))
            intent.putExtra("title", "Syarat & Ketentuan")
            startActivity(intent)
        }
        biomatricState()
        return binding.root
    }

    @SuppressLint("SetTextI18n")
    fun loadData() {

        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = myContext.getMember()
            val member = data.getJSONObject("data")
            val address = data.getJSONArray("address")
            binding.name.text = member.getString("name")
            binding.uid.text = "UID : " + member.getString("code")
            if (member.getString("image") == "null") {
                myContext.loadImage(
                    "${BuildConfig.HOST_URL}images/users.png",
                    binding.profileImage
                )
            } else {
                Glide.with(myContext).load(member.getString("image"))
                    .into(binding.profileImage)
            }
            binding.biometrik.setOnClickListener {
                // 1) device harus support biometrik
                if (!BiometricHelper.isAvailable(myContext)) {
                    myContext.showToast("Perangkat tidak mendukung biometrik / belum diaktifkan di sistem", false)
                    return@setOnClickListener
                }

                // 2) kalau SUDAH diaktifkan → nonaktifkan
                if (BiometricHelper.isEnabled(myContext)) {
                    BiometricHelper.disableBiometric(myContext)
                    myContext.showToast("Biometrik Dinonaktifkan", true)
                    biomatricState() // refresh icon
                    return@setOnClickListener
                }

                // 3) kalau BELUM diaktifkan → aktifkan (butuh codeMember dari sesi login normalmu)
                BiometricHelper.enableBiometric(
                    activity = requireActivity(),
                    codeMember = myContext.getCode(),
                    onSuccess = {
                        myContext.showToast("Biometrik Diaktifkan", true)
                        biomatricState()
                    },
                    onError = {
                        myContext.showToast(it, false)
                    }
                )
            }

            if (address.length() > 0) {
                binding.updateAddress.visibility = View.GONE
            } else {
                binding.updateAddress.visibility = View.VISIBLE
            }
            val upllibe = myContext.getUpline(member.getString("upline"))
            if(upllibe.has("data")){
                val up = upllibe.getJSONObject("data")
                binding.callSponsor.setOnClickListener {
                    val pesan = "Halo Upline, saya butuh bantuan untuk aplikasi japripay"
                    val intent = Intent(Intent.ACTION_VIEW,
                        "https://wa.me/${up.getString("phone")}?text=${Uri.encode(pesan)}".toUri())
                    startActivity(intent)
                }
            }

            binding.updateAddress.setOnClickListener {
                val intent = Intent(myContext, EditProfilActivity::class.java)
                intent.putExtra("type", "address")
                startActivity(intent)
            }

        }
        binding.editProfil.setOnClickListener {
            val intent = Intent(myContext, EditProfilActivity::class.java)
            activityLauncher.launch(intent)
        }
        binding.keuangan.setOnClickListener {
            val intent = Intent(myContext, CommingSoonActivity::class.java)
            activityLauncher.launch(intent)
        }

        lifecycleScope.launch {
            val stat = withContext(Dispatchers.IO) { CacheUtils.getCacheStat(myContext) }
            binding.hapusChace.text = "Hapus Chace : ${humanize(stat.bytes)}"
        }
        binding.hapusChace.setOnClickListener {
            clearNow(myContext)
        }
    }
    private fun refreshCacheSize(context: Context) {
        lifecycleScope.launch {
            val stat = withContext(Dispatchers.IO) { CacheUtils.getCacheStat(context) }
            binding.hapusChace.text = "Hapus Chace : ${humanize(stat.bytes)}"
        }
    }
    private fun clearNow(context: Context) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { CacheUtils.clearCache(context) }
            refreshCacheSize(context)
        }
    }
    fun biomatricState() {
        if (BiometricHelper.isEnabled(myContext)) {
            binding.state.setImageResource(R.drawable.state_on)
        } else {
            binding.state.setImageResource(R.drawable.state_off)
        }
    }

    private val activityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadData()
        }
    }
}