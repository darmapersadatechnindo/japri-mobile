package com.versi05.japripay.japripay.topbar

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentKeluargaBinding
import com.versi05.japripay.databinding.ItemKeluargaBinding
import com.versi05.japripay.libs.TextUtils.setRequiredLabel
import com.versi05.japripay.rest.PrimaryServer.cekDevice
import com.versi05.japripay.rest.PrimaryServer.getMember
import com.versi05.japripay.rest.PrimaryServer.registerUser
import kotlinx.coroutines.launch


class KeluargaFragment : Fragment() {
    private lateinit var binding: FragmentKeluargaBinding
    private lateinit var myContext: Context
    private lateinit var familyAdapter : BaseAdapter<ItemKeluargaBinding>
    var isPasswordVisible = false
    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentKeluargaBinding.inflate(inflater, container, false)
        binding.lnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        binding.labelName.setRequiredLabel("Nama Lengkap")
        binding.labelPhone.setRequiredLabel("Nomor Telepon")
        binding.labelPassword.setRequiredLabel("Password")
        myContext = context ?: return binding.root
        binding.toggle.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {

                binding.password.transformationMethod = null
                binding.toggle.setImageResource(R.drawable.ic_hide)
            } else {
                binding.password.transformationMethod = PasswordTransformationMethod()
                binding.toggle.setImageResource(R.drawable.ic_hide)
            }
            binding.password.setSelection(binding.password.text.length)
        }
        cekCount()
        binding.submit.setOnClickListener {
            if(binding.name.text.toString() == ""){
                binding.name.error = "Nama Lengkap tidak boleh kosong"
                return@setOnClickListener
            }
            if(binding.phone.text.toString() == ""){
                binding.phone.error = "Nomor Telepon tidak boleh kosong"
                return@setOnClickListener
            }
            if(binding.password.text.toString() == ""){
                binding.password.error = "Password tidak boleh kosong"
                return@setOnClickListener
            }
            lifecycleScope.launch {
                myContext = context ?: return@launch
                binding.submit.apply {
                    isEnabled = false
                    setBackgroundResource(R.drawable.btn_pink)
                    text = "Loading...."
                    setTextColor(ContextCompat.getColor(context, R.color.red))
                }
                val phones = binding.ccp.selectedCountryCodeWithPlus + binding.phone.text.toString()
                val response = myContext.registerUser(
                    name = binding.name.text.toString(),
                    phone = phones,
                    password = binding.password.text.toString(),
                    upline = binding.upline.text.toString()
                )
                if(response.getInt("code") == 200){
                    myContext.showToast("Pendaftaran Berhasil",true)
                    binding.name.setText("")
                    binding.phone.setText("")
                    binding.password.setText("")
                }else{
                    myContext.showToast(response.getString("message"),false)
                }
                binding.submit.apply {
                    isEnabled = true
                    setBackgroundResource(R.drawable.btn_gradient)
                    text = "Submit"
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                }
                cekCount()
            }
        }
        familyAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemKeluargaBinding::inflate,
            bind = {binding,json->
                binding.name.text = json.getString("name")
                binding.phone.text = json.getString("phone")
            }
        )
        binding.listKeluarga.apply {
            adapter = familyAdapter
            layoutManager = LinearLayoutManager(myContext)
        }
        return binding.root
    }
    @SuppressLint("SetTextI18n")
    fun cekCount(){
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val response = myContext.cekDevice()

            val count = response.getInt("count")
            if(count > 1){
                binding.titleList.visibility = View.VISIBLE
            }else{
                binding.titleList.visibility = View.GONE
            }
            familyAdapter.updateDataFromJsonArray(response.getJSONArray("data"))
            val user = myContext.getMember()
            val member = user.getJSONObject("data")
            binding.upline.setText(member.getString("code"))
            if(count > 5){
                binding.enable.visibility = View.VISIBLE
                binding.disable.visibility = View.GONE
                binding.submit.visibility = View.GONE
                binding.form.visibility = View.GONE
            }else{
                binding.disable.visibility = View.GONE
                binding.enable.visibility = View.VISIBLE
                binding.submit.visibility = View.VISIBLE
                binding.form.visibility = View.VISIBLE
            }
            binding.count.text = "${count-1} User"
        }
    }

}