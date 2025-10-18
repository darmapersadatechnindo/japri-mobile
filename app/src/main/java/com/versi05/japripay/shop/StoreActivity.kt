package com.versi05.japripay.shop

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.ActivityStoreBinding
import com.versi05.japripay.shop.fragment.DetailStoreFragment
import com.versi05.japripay.shop.fragment.ProductStoreFragment
import com.versi05.japripay.shop.fragment.ReviewFragment

class StoreActivity : BaseActivity() {
    private lateinit var binding: ActivityStoreBinding
    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        val name = intent.getStringExtra("name").toString()
        val image = intent.getStringExtra("image").toString()
        val code = intent.getStringExtra("code").toString()
        loadImage(image,binding.profileImage)
        binding.name.text = name
        binding.uid.text = "UID $code"
        loadFragment(DetailStoreFragment(),code)
        binding.tabLayout.apply {
            addTab(newTab().setText("Detail"))
            addTab(newTab().setText("Product"))
            addTab(newTab().setText("Review"))
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    when (tab?.position) {
                        0 -> loadFragment(DetailStoreFragment(),code)
                        1 -> loadFragment(ProductStoreFragment(),code)
                        2 -> loadFragment(ReviewFragment(),code)
                    }
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
        }
    }
    private fun loadFragment(fragment: Fragment,code:String) {
        val bundle = Bundle()
        bundle.putString("code", code)
        fragment.arguments = bundle
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}