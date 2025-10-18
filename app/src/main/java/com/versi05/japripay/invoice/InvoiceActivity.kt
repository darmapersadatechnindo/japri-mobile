package com.versi05.japripay.invoice

import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.databinding.ActivityInvoiveBinding

class InvoiceActivity : BaseActivity() {
    private lateinit var binding: ActivityInvoiveBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiveBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {

                }
            })
        val uri = intent?.data
        var type: String
        var category: String
        var invoice: String
        if(uri != null){
            invoice = uri.getQueryParameter("invoice").toString()
            type = "done"
        }else{
            invoice = intent.getStringExtra("invoice").toString()
            type = intent.getStringExtra("type").toString()
        }
        val regex = invoice.split("-")
        category = if(regex[0] == "pra"){
            "ppob"
        }else if(regex[0] == "order"){
            "order"
        }else{
            "topup"
        }
        if(type == "payment"){
            loadFragment(InvoicePaymentFragment(),invoice)
        }else{
            when (category) {
                "ppob" -> {
                    loadFragment(InvoicePpobFragment(),invoice)
                }
                "order" -> {
                    loadFragment(InvoiceOrderFragment(),invoice)
                }
                else -> {
                    loadFragment(InvoiceTopUpFragment(),invoice)
                }
            }
        }
    }
    fun loadFragment(fragment: Fragment,invoice:String) {
        val bundle = Bundle()
        bundle.putString("invoice", invoice)
        fragment.arguments = bundle
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}