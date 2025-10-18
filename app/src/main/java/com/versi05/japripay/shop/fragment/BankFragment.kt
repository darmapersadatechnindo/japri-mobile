package com.versi05.japripay.shop.fragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.FragmentBankBinding
import com.versi05.japripay.databinding.ItemBankBinding
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.PrimaryServer.getBank
import com.versi05.japripay.rest.PrimaryServer.getMember
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.json.JSONArray
import org.json.JSONObject


class BankFragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentBankBinding
    private lateinit var baseAdapter: BaseAdapter<ItemBankBinding>
    private lateinit var myContext: Context
    private var total: String? = null
    private var bankArray = JSONArray()
    var onItemClick: ((json: JSONObject) -> Unit)? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        total = arguments?.getString("total")
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentBankBinding.inflate(layoutInflater, container, false)
        lifecycleScope.launch {
            myContext = context?: return@launch
            val data = myContext.getMember()
            val member = data.getJSONObject("data")
            binding.balance.text = formatRupiah(member.getString("balance"))
            total?.toInt()?.let {
                if(it > member.getInt("balance")){
                    binding.lnPulsa.background = ContextCompat.getDrawable(myContext,R.drawable.btn_pink)
                    binding.balance.setTextColor(ContextCompat.getColor(myContext,R.color.red))
                    binding.isBalance.visibility = GONE
                }else{
                    binding.lnPulsa.background = ContextCompat.getDrawable(myContext,R.drawable.bg_ligh_gray)
                    binding.balance.setTextColor(ContextCompat.getColor(myContext,R.color.black))
                    binding.isBalance.visibility = VISIBLE
                }
            }
        }
        binding.lnPulsa.setOnClickListener {
            val json = JSONObject()
            json.put("code", "jpay")
            json.put("bank", "Japri Pay")
            json.put("number", "")
            json.put("name", "")
            json.put("otomatis", 1)
            json.put("admin", 0)
            json.put("status", 1)
            json.put("icon", "")

            onItemClick?.invoke(json)
            dismiss()
        }
        baseAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemBankBinding::inflate,
            bind = { holder, item ->
                holder.bank.text = item.getString("bank")
                if (item.getInt("otomatis") == 1) {
                    holder.otomatis.text = "Otomatis"
                } else {
                    holder.otomatis.text = "Manual"
                }
                requireContext().loadImage(
                    item.getString("icon"),
                    holder.icon
                )
            },
            filterPredicate = null
        )
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val bank = myContext.getBank()
            val filteredList = mutableListOf<JSONObject>()

            for (i in 0 until bank.length()) {
                val item = bank.getJSONObject(i)
                val status = item.optInt("status")
                val otomatis = item.optInt("otomatis")
                if (status == 1 && otomatis == 1) {
                    filteredList.add(item)
                }
            }
            for (item in filteredList) {
                bankArray.put(item)
            }
            baseAdapter.updateDataFromJsonArray(bankArray)
            binding.listBank.apply {
                adapter = baseAdapter
                layoutManager = LinearLayoutManager(myContext)
            }
        }
        baseAdapter.onItemClick = {json,holder->
            onItemClick?.invoke(json)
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