package com.versi05.japripay.auth

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentForgotBinding
import com.versi05.japripay.libs.TextUtils.setRequiredLabel
import com.versi05.japripay.rest.PrimaryServer.getConfig
import com.versi05.japripay.rest.PrimaryServer.sendOtp
import kotlinx.coroutines.launch


class ForgotFragment : Fragment() {
    private lateinit var binding: FragmentForgotBinding
    private lateinit var myContext: Context
    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
       binding = FragmentForgotBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        myContext.loadImage("${BuildConfig.HOST_URL}images/phone.png",binding.images)
        binding.labelPhone.setRequiredLabel("Nomor HP")
        binding.back.setOnClickListener {
            if (requireActivity().supportFragmentManager.backStackEntryCount > 0) {
                requireActivity().supportFragmentManager.popBackStack()
            } else {
                requireActivity().finish()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (requireActivity().supportFragmentManager.backStackEntryCount > 0) {
                        requireActivity().supportFragmentManager.popBackStack()
                    } else {
                        requireActivity().finish()
                    }
                }
            })
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val conf = myContext.getConfig()
            binding.callCs.setOnClickListener {
                val nomorWa = conf.getString("wa_cs")
                val pesan = "Halo admin, saya butuh bantuan untuk recovery password saya"
                val url = "https://wa.me/$nomorWa?text=${Uri.encode(pesan)}"

                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.data = url.toUri()
                    startActivity(intent)
                } catch (_: Exception) {
                    myContext.showToast("WhatsApp tidak ditemukan", false)
                }
            }
        }
        binding.submit.setOnClickListener {

            val phone = binding.ccp.selectedCountryCode + binding.phone.text.toString().trim()
            if(binding.phone.text.toString().trim().isEmpty()){
                myContext.showToast("Nomor HP tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(phone.length < 10){
                myContext.showToast("Nomor HP tidak valid",false)
                return@setOnClickListener
            }
            lifecycleScope.launch {
                myContext = context ?: return@launch
                binding.submit.apply {
                    isEnabled = false
                    setBackgroundResource(R.drawable.btn_pink)
                    text = "Loading...."
                    setTextColor(ContextCompat.getColor(context, R.color.red))
                }
                val response = myContext.sendOtp(phone)
                if (response.getInt("code") == 200){
                    (requireActivity() as AuthActivity).navigateToOtp(phone)
                }else{
                    myContext.showToast(response.getString("message").toString(),false)
                }
                binding.submit.apply {
                    isEnabled = true
                    setBackgroundResource(R.drawable.btn_gradient)
                    text = "Kirim"
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                }
            }
        }
        return binding.root
    }
}