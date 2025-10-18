package com.versi05.japripay.japripay

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.databinding.ActivityTopBarBinding
import com.versi05.japripay.japripay.topbar.CardFragment
import com.versi05.japripay.japripay.topbar.KeluargaFragment
import com.versi05.japripay.japripay.topbar.TopUpFragment
import com.versi05.japripay.japripay.topbar.TransferFragment

class TopBarActivity : BaseActivity() {
    private lateinit var binding: ActivityTopBarBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTopBarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setView(binding.root)
        val type = intent.getStringExtra("type").toString()
        when (type) {
            "topup"->{
                lightMode(true)
                loadFragment(TopUpFragment())
            }
            "transfer"->{
                lightMode(true)
                loadFragment(TransferFragment())
            }
            "card"->{
                lightMode(false)
                loadFragment(CardFragment())
            }
            "keluarga"->{
                lightMode(true)
                loadFragment(KeluargaFragment())
            }
        }
    }
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}