package com.versi05.japripay.auth

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.versi05.japripay.R
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentAuthBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.libs.SessionManager.saveSession
import com.versi05.japripay.libs.TextUtils.md5
import com.versi05.japripay.libs.TextUtils.setRequiredLabel
import com.versi05.japripay.profil.WebsiteActivity
import com.versi05.japripay.rest.PrimaryServer.authUser
import com.versi05.japripay.rest.PrimaryServer.getConfig
import kotlinx.coroutines.launch
import kotlin.random.Random


class AuthFragment : Fragment() {
    private lateinit var binding: FragmentAuthBinding
    var isPasswordVisible = false
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAuthBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.labelPhone.setRequiredLabel("Nomor HP")
        binding.labelPassword.setRequiredLabel("Password")
        binding.toggle.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {

                binding.password.transformationMethod = null
                binding.toggle.setImageResource(R.drawable.ic_hide)
            } else {
                binding.password.transformationMethod = PasswordTransformationMethod()
                binding.toggle.setImageResource(R.drawable.ic_hide)
            }
            binding.password.setSelection(binding.password.text.length)
        }
        binding.numberOne.text = Random.nextInt(1, 10).toString()
        binding.numberTwo.text = Random.nextInt(1, 10).toString()
        binding.submit.setOnClickListener {
            if (validation()) {
                submitUrl()
            }
        }
        binding.register.setOnClickListener {
            (requireActivity() as AuthActivity).navigateToRegister()
        }
        binding.forgot.setOnClickListener {
            (requireActivity() as AuthActivity).navigateToForgot()
        }
        binding.back.setOnClickListener {
            requireActivity().finish()
        }
        binding.lnBack.setOnClickListener {
            requireActivity().finish()
        }
        return binding.root
    }

    fun validation(): Boolean {
        val phone = binding.phone.text.toString()
        val password = binding.password.text.toString()
        val answer = binding.answer.text.toString()
        if (phone.isEmpty()) {
            myContext.showToast("Nomor HP tidak boleh kosong", false)
            return false
        }
        if (password.isEmpty()) {
            myContext.showToast("Password tidak boleh kosong", false)
            return false
        }
        if (answer.isEmpty()) {
            myContext.showToast("Jawaban tidak boleh kosong", false)
            return false

        }
        val sum = binding.numberOne.text.toString().toInt() +
                binding.numberTwo.text.toString().toInt()
        if (binding.answer.text.toString().toInt() != sum) {
            myContext.showToast("Jumlah yang anda masukan salah", false)
            return false

        }
        return true
    }

    @SuppressLint("SetTextI18n")
    fun submitUrl() {
        lifecycleScope.launch {
            val ctx = context ?: return@launch
            binding.submit.apply {
                isEnabled = false
                setBackgroundResource(R.drawable.btn_pink)
                text = "Loading...."
                setTextColor(ContextCompat.getColor(context, R.color.red))
            }
            val phones = binding.ccp.selectedCountryCode + binding.phone.text.toString().trim()
            val password = md5(binding.password.text.toString().trim())
            val response = ctx.authUser(phones, password)
            val conf = ctx.getConfig()
            Log.d("resposeAuth", response.toString())
            if (response.getInt("code") == 200) {
                ctx.saveSession(response.getString("data"))
                ctx.showToast(response.getString("message"), true)
                if(response.getInt("migrasi") == 0){
                    val url = "https://v2.tokojapri.com/migrasi_umum.php?card="
                    val intent = Intent(myContext, WebsiteActivity::class.java)
                    intent.putExtra("url", url)
                    intent.putExtra("title", "Migrasi Versi")
                    startActivity(intent)
                }else{
                    startActivity(Intent(ctx, HomeActivity::class.java))
                    requireActivity().finish()
                }
            } else {
                val message = response.getString("message")
                ctx.showToast(message.toString(), false)
            }

            binding.submit.apply {
                isEnabled = true
                setBackgroundResource(R.drawable.btn_gradient)
                text = "Login"
                setTextColor(ContextCompat.getColor(context, R.color.white))
            }
        }
    }
}