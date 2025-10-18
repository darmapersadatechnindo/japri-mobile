package com.versi05.japripay.japripay.topbar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentCardBinding
import com.versi05.japripay.libs.TextUtils.encrypt
import com.versi05.japripay.rest.PrimaryServer.getMember
import kotlinx.coroutines.launch


class CardFragment : Fragment() {
    private lateinit var binding: FragmentCardBinding
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCardBinding.inflate(inflater, container, false)
        binding.title.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = myContext.getMember()
            val member = data.getJSONObject("data")
            binding.name.text = member.getString("name")
            binding.phone.text = member.getString("phone")
            val urlReff = BuildConfig.BASE_URL + "reff/" + member.getString("code")
            binding.referral.text = urlReff
            if(member.getString("image") == "null"){
                myContext.loadImage(
                    "${BuildConfig.HOST_URL}images/users.png",
                    binding.profileImage
                )
            }else{
                Glide
                    .with(myContext)
                    .load(member.getString("image"))
                    .into(binding.profileImage)
            }
            binding.lnReferral.setOnClickListener {
                copyToClipboard(urlReff)
            }
            val qrData = member.getString("phone")+"#"+member.getString("name")+"#"+member.getString("code")
            val ecncryptData = encrypt(qrData,BuildConfig.SECRET_KEY)
            val urlQr =
                "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=$ecncryptData"
            myContext.loadImage(urlQr,binding.qrcode)
        }
        return binding.root
    }
    fun copyToClipboard(text: CharSequence){
        val clipboard = myContext.getSystemService(Context.CLIPBOARD_SERVICE)
                as ClipboardManager
        val clip = ClipData.newPlainText("label",text)
        clipboard.setPrimaryClip(clip)
        myContext.showToast("Link Referral Berhasil Disalin",true)
    }

}