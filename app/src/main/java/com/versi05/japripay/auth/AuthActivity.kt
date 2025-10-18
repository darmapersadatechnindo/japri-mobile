package com.versi05.japripay.auth

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.databinding.ActivityAuthBinding

class AuthActivity : BaseActivity() {
    private lateinit var binding: ActivityAuthBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setView(binding.main)
        lightMode(true)

        if (savedInstanceState == null) {
            navigateFragment(AuthFragment(), addToBackStack = false)
        }
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (supportFragmentManager.backStackEntryCount > 0) {
                        supportFragmentManager.popBackStack()
                    } else {
                        finish()
                    }
                }
            })
    }
    fun navigateToRegister() {
        navigateFragment(RegisterFragment(), "register")
    }

    fun navigateToForgot() {
        navigateFragment(ForgotFragment(), "forgot")
    }

    fun navigateToLogin() {
        navigateFragment(AuthFragment(), "auth")
    }

    fun navigateToOtp(phone: String) {
        val otpFragment = OtpFragment().apply {
            arguments = Bundle().apply {
                putString("phone", phone)
            }
        }
        navigateFragment(otpFragment, "otp")
    }

    private fun navigateFragment(fragment: Fragment, backStackTag: String? = null, addToBackStack: Boolean = true) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .apply {
                if (addToBackStack && backStackTag != null) {
                    addToBackStack(backStackTag)
                }
            }
            .commit()
    }
}