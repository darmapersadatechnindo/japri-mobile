package com.versi05.japripay.japripay

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.ContactsContract
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.ActivityPascabayarBinding
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.libs.TextUtils.setRequiredLabel
import com.versi05.japripay.rest.PrimaryServer.getPascabayar
import com.versi05.japripay.rest.TransactionServer.cekPasca
import kotlinx.coroutines.launch
import kotlin.toString

class PascabayarActivity : BaseActivity() {
    private lateinit var binding: ActivityPascabayarBinding
    private var product = ""
    private var code = ""
    private var type = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPascabayarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.lnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        type = intent.getStringExtra("type").toString()
        binding.title.text = "Tagihan $type"
        binding.labelPhone.setRequiredLabel("Nomor Pelanggan")
        binding.labelOperator.setRequiredLabel("Operator")
        lifecycleScope.launch {
            val response = getPascabayar(type)
            val brandList = mutableListOf<String>()
            val codeList = mutableListOf<String>()
            for (i in 0 until response.length()) {
                val item = response.getJSONObject(i)
                val brand = item.getString("name")
                val code = item.getString("code")
                if (brand.isNotEmpty() && !brandList.contains(brand)) {
                    brandList.add(brand)
                    codeList.add(code)
                }
            }
            val adapterPasca = ArrayAdapter(
                this@PascabayarActivity,
                R.layout.simple_spinner_item,
                brandList
            )
            adapterPasca.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.dropdownOperator.setAdapter(adapterPasca)
            binding.dropdownOperator.threshold = 1
            binding.dropdownOperator.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus && adapterPasca.count > 0) {
                    binding.dropdownOperator.post { binding.dropdownOperator.showDropDown() }
                }
            }
            binding.dropdownOperator.setOnClickListener {
                if (adapterPasca.count > 0) binding.dropdownOperator.showDropDown()
            }

            binding.dropdownOperator.setOnItemClickListener { _, _, position, _ ->
                product = brandList[position]
                code = codeList[position]
            }
        }
        binding.loadContact.setOnClickListener {
            val intent =
                Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            contactLauncher.launch(intent)
        }
        binding.submit.setOnClickListener {
            if(binding.phone.text.toString().isEmpty()){
                showToast("Nomor Pelanggan tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(product.isEmpty()){
                showToast("Operator tidak boleh kosong",false)
                return@setOnClickListener
            }
            lifecycleScope.launch {
                binding.submit.apply {
                    isEnabled = false
                    setBackgroundResource(R.drawable.btn_pink)
                    text = "Loading...."
                    setTextColor(ContextCompat.getColor(context, R.color.red))
                }
                val response = cekPasca(code,binding.phone.text.toString())
                if(response.getInt("code") == 200){
                    val data = response.getJSONObject("result").getJSONObject("data")
                    val amount = data.getInt("selling_price") - data.getInt("admin")
                    binding.lnCek.visibility = View.GONE
                    binding.lnResult.visibility = View.VISIBLE
                    binding.customer.text = data.getString("customer_no")
                    binding.name.text = data.getString("customer_name")
                    binding.produk.text = product
                    binding.amount.text = formatRupiah(amount.toString())
                    binding.admin.text = formatRupiah(data.getString("admin"))
                    binding.total.text = formatRupiah(data.getString("selling_price"))
                }else{
                    showToast("Tagihan belum tersedia atau sudah dibayarkan",false)
                }
                binding.submit.apply {
                    isEnabled = true
                    setBackgroundResource(R.drawable.btn_gradient)
                    text = "Cek Tagihan"
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                }
            }
        }
    }
    private val contactLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val contactUri = result.data?.data ?: return@registerForActivityResult
                val cursor = contentResolver.query(contactUri, null, null,
                    null, null)
                if (cursor?.moveToFirst() == true) {
                    val phoneIndex =
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val rawNumber = cursor.getString(phoneIndex)
                    var number = rawNumber.replace(Regex("[^\\d]"), "")
                    binding.phone.setText(number)
                }
                cursor?.close()
            }
        }
}