package com.versi05.japripay.shop.fragment

import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.components.ProductStore.showProductStore
import com.versi05.japripay.databinding.FragmentProductStoreBinding
import com.versi05.japripay.rest.PrimaryServer.productStore
import kotlinx.coroutines.launch


class ProductStoreFragment : Fragment() {
    private var code: String? = null
    private lateinit var myContext : Context
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            code = it.getString("code")
        }
    }
    private lateinit var binding: FragmentProductStoreBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProductStoreBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        loadProduct()
        return binding.root
    }
    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("product_updated", false) ?: false
                if (updated) {
                    loadProduct()
                }
            }
        }
    fun loadProduct(){
        myContext.showProductStore(
            binding.shimmerRecyclerView,
            binding.listProduct,
            this,
            launcher,
            code = code.toString()
        )
    }
}