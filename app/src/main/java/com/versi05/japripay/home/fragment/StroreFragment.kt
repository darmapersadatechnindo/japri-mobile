package com.versi05.japripay.home.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.google.android.material.tabs.TabLayout
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.auth.AuthActivity
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.FragmentStroreBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.home.UpgradeActivity
import com.versi05.japripay.home.fragment.store.AddProductFragment
import com.versi05.japripay.home.fragment.store.BalanceStoreFragment
import com.versi05.japripay.home.fragment.store.OrderStoreFragment
import com.versi05.japripay.libs.SessionManager.isLogin
import com.versi05.japripay.rest.PrimaryServer.getMember
import kotlinx.coroutines.launch


class StroreFragment : Fragment() {
    private lateinit var binding: FragmentStroreBinding
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentStroreBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.back.setOnClickListener {
            (requireActivity() as HomeActivity).navigateToHome()
        }
        if(myContext.isLogin()){
            binding.lnLogin.visibility = View.GONE
            lifecycleScope.launch {
                val user = myContext.getMember()
                val data = user.getJSONObject("data")
                if(data.getInt("type") == 0){
                    binding.lnUpgrade.visibility = View.VISIBLE
                    binding.btnUpgrade.setOnClickListener {
                        requireActivity().startActivity(Intent(myContext, UpgradeActivity::class.java))
                    }
                }else{
                    loadFragment(AddProductFragment())
                    binding.tabLayout.apply {
                        addTab(newTab().setText("Produk"))
                        addTab(newTab().setText("Orderan"))
                        addTab(newTab().setText("Keuangan"))
                        tabMode = TabLayout.MODE_FIXED
                        addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                            override fun onTabSelected(tab: TabLayout.Tab?) {
                                when (tab?.position) {
                                    0 -> loadFragment(AddProductFragment())
                                    1 -> loadFragment(OrderStoreFragment())
                                    2 -> loadFragment(BalanceStoreFragment())
                                }
                            }
                            override fun onTabUnselected(tab: TabLayout.Tab?) {}
                            override fun onTabReselected(tab: TabLayout.Tab?) {}
                        })
                    }
                }
            }

        }else{
            binding.lnLogin.visibility = View.VISIBLE
            val imgUrl = BuildConfig.HOST_URL+"images/img_protect.png"
            myContext.loadImage(imgUrl,binding.imgProtected,false)
            binding.btnLogin.setOnClickListener {
                requireActivity().startActivity(Intent(myContext, AuthActivity::class.java))
            }
        }
        return binding.root
    }
    private fun loadFragment(fragment: Fragment) {
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.frame_store, fragment)
            .commit()
    }
}