package com.versi05.japripay.base

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.versi05.japripay.R
import com.versi05.japripay.databinding.ActivityCommingSoonBinding
import com.versi05.japripay.home.HomeActivity

class CommingSoonActivity : BaseActivity() {
    private lateinit var binding: ActivityCommingSoonBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommingSoonBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.lnBack.setOnClickListener {
            finish()
        }
        binding.home.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }
    }
}