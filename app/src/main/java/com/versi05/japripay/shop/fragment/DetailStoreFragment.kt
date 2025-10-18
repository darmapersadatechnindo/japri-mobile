package com.versi05.japripay.shop.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentDetailStoreBinding
import com.versi05.japripay.libs.TextUtils.city
import com.versi05.japripay.libs.TextUtils.getTimeAgo
import com.versi05.japripay.rest.PrimaryServer.infoStore
import kotlinx.coroutines.launch

class DetailStoreFragment : Fragment() {

    private var code: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            code = it.getString("code")
        }
    }
    private lateinit var binding: FragmentDetailStoreBinding
    private lateinit var myContext : Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDetailStoreBinding.inflate(inflater, container, false)
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val response = myContext.infoStore(code.toString())
            val data = response.getJSONObject("data")
            val toko = data.getJSONObject("toko")
            binding.name.text = toko.getString("name")
            binding.kota.text = city(data.getString("kota"))
            binding.gabung.text = getTimeAgo(toko.getString("created_at"))
            binding.produk.text = data.getString("produk")
            binding.ratting.text = data.getString("nilai")
        }
        return binding.root
    }
}