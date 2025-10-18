package com.versi05.japripay.home.fragment.store

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import com.versi05.japripay.components.ProductStore.showProductStore
import com.versi05.japripay.databinding.FragmentAddProductBinding
import com.versi05.japripay.libs.SessionManager.getCode
import com.versi05.japripay.shop.AddProductActivity

class AddProductFragment : Fragment() {
    private lateinit var binding: FragmentAddProductBinding
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddProductBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        loadData()
        binding.addProduct.setOnClickListener {
            val intent = Intent(myContext, AddProductActivity::class.java)
            launcher.launch(intent)
        }
        return binding.root
    }
    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("product_updated", false) ?: false
                if (updated) {
                    loadData()
                }
            }
        }
    fun loadData(){
        myContext.showProductStore(
            binding.shimmerRecyclerView,
            binding.listProduct,
            this,
            launcher,
            code = myContext.getCode()
        )
    }
}