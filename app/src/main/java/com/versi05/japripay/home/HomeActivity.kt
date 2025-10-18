package com.versi05.japripay.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.databinding.ActivityHomeBinding
import com.versi05.japripay.home.fragment.HomeFragment
import com.versi05.japripay.home.fragment.PesananFragment
import com.versi05.japripay.home.fragment.ProfilFragment
import com.versi05.japripay.home.fragment.StroreFragment
import com.versi05.japripay.video.ViewActivity

class HomeActivity : BaseActivity() {
    private lateinit var binding: ActivityHomeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        loadFragment(HomeFragment())
        binding.bottomNavigation.isItemActiveIndicatorEnabled = false
        binding.bottomNavigation.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    lightMode(false)
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfilFragment())
                    lightMode(false)
                    true
                }
                R.id.nav_shop -> {
                   val intent = Intent(this, ViewActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_store -> {
                    loadFragment(StroreFragment())
                    lightMode(false)
                    true
                }
                R.id.nav_pesanan -> {
                    lightMode(false)
                    loadFragment(PesananFragment())
                    true
                }
                else -> false
            }
        }

        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {

                }
            })
    }
    fun navigateToHome(){
        binding.bottomNavigation.selectedItemId = R.id.nav_home
        binding.bottomNavigation.isItemActiveIndicatorEnabled = false
    }
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}