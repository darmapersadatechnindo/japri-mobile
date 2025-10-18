package com.versi05.japripay.components

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.versi05.japripay.R
import com.versi05.japripay.databinding.ToastBinding

fun Context.showToast(message: String,isSuccess: Boolean) {
    val binding = ToastBinding.inflate(LayoutInflater.from(this))
    binding.message.text = message
    if (isSuccess) {
        binding.icon.setImageResource(R.drawable.ic_success)
        binding.content.background = ContextCompat.getDrawable(this, R.drawable.toast_success)
    } else {
        binding.icon.setImageResource(R.drawable.ic_error)
        binding.content.background = ContextCompat.getDrawable(this, R.drawable.toast_error)
    }

    Toast(this).apply {
        duration = Toast.LENGTH_LONG
        view = binding.root
        setGravity(Gravity.TOP, 0, 100)
        show()
    }
}