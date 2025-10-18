package com.versi05.japripay.home.fragment.store

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.versi05.japripay.R
import com.versi05.japripay.databinding.FragmentOrderStoreBinding


class OrderStoreFragment : Fragment() {
    private lateinit var binding: FragmentOrderStoreBinding
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOrderStoreBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        return binding.root
    }

}