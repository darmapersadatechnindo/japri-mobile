package com.versi05.japripay.shop.fragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentAddVariantBinding
import com.versi05.japripay.libs.TextUtils.setRequiredLabel

class AddVariantFragment : BottomSheetDialogFragment() {
    private lateinit var binding : FragmentAddVariantBinding
    var onItemClick: ((name:String, stock:String, price:String, weight:String) -> Unit)? = null
    private lateinit var myContext : Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddVariantBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.labelName.setRequiredLabel("Nama Varian")
        binding.labelStok.setRequiredLabel("Stok")
        binding.labelPrice.setRequiredLabel("Harga")
        binding.labelSweight.setRequiredLabel("Berat")
        binding.submit.setOnClickListener {
            if(binding.name.text.toString().isEmpty()){
                myContext.showToast("Nama tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.stok.text.toString().isEmpty()){
                myContext.showToast("Stok tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.price.text.toString().isEmpty()){
                myContext.showToast("Harga tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.weight.text.toString().isEmpty()){
                myContext.showToast("Berat tidak boleh kosong",false)
                return@setOnClickListener
            }
            val name = binding.name.text.toString()
            val stock = binding.stok.text.toString()
            val price = binding.price.text.toString()
            val weight = binding.weight.text.toString()
            onItemClick?.invoke(name, stock, price, weight )
            dismiss()
        }
        return binding.root
    }
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}