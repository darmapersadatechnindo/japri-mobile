package com.versi05.japripay.topbar

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.databinding.ActivityJapriChatBinding

class JapriChatActivity : BaseActivity() {
    private var isExpanded = false
    private lateinit var binding: ActivityJapriChatBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJapriChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val resultIntent = Intent()
                    resultIntent.putExtra("cart_updated", true)
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
            })
    }
}