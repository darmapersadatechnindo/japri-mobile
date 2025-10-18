package com.versi05.japripay.japripay


import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.ActivityPrabayarBinding
import com.versi05.japripay.databinding.DetailPrabayarBinding
import com.versi05.japripay.databinding.ItemBankBinding
import com.versi05.japripay.databinding.ItemLastTrxBinding
import com.versi05.japripay.invoice.InvoiceActivity
import com.versi05.japripay.libs.BottomDialogUtil
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.libs.TextUtils.getOperator
import com.versi05.japripay.rest.PrimaryServer.getBank
import com.versi05.japripay.rest.PrimaryServer.getMember
import com.versi05.japripay.rest.TransactionServer.lastTrxPrabayar
import com.versi05.japripay.rest.TransactionServer.trxPrabayar
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.ceil
import kotlin.random.Random
import kotlin.toString

class PrabayarActivity : BaseActivity() {
    private lateinit var binding: ActivityPrabayarBinding
    private lateinit var confPrabayar: ConfigPrabayar
    private var operator = ""
    private var type = ""
    private var balances = 0
    private var harga = 0
    private var isBalances = false
    private var bankCode = ""
    private var bankName = ""
    private var codeTrx = 0
    private var admins = 0
    private var totals = 0
    private var bankArray = JSONArray()
    private lateinit var bottomDialogUtil: BottomDialogUtil<DetailPrabayarBinding>
    private lateinit var lastAdapter: BaseAdapter<ItemLastTrxBinding>
    private lateinit var bankAdapter: BaseAdapter<ItemBankBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrabayarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        binding.back.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        type = intent.getStringExtra("type").toString()
        lastAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemLastTrxBinding::inflate,
            bind = {bind,item->
              bind.customer.text = item.getString("customer")
            },
        )
        binding.lastTransaction.apply {
            adapter = lastAdapter
            layoutManager = LinearLayoutManager(
                this@PrabayarActivity,
                LinearLayoutManager.HORIZONTAL,
                false
                )
        }
        lifecycleScope.launch {
            val last = lastTrxPrabayar(type)
            Log.e("lastTrx",last.toString())
            lastAdapter.updateDataFromJsonArray(last)
        }
        lastAdapter.onItemClick = { json, holder ->
            loadData(json.getString("customer"))
        }
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    finish()
                }
            })
        confPrabayar = ConfigPrabayar(
            this,
            binding,
            this
        )
        setupView()
        binding.loadContact.setOnClickListener {
            val intent =
                Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            contactLauncher.launch(intent)
        }
        lifecycleScope.launch {
            val user = getMember()
            val member = user.getJSONObject("data")
            balances = member.getInt("balance")
        }
        bankAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemBankBinding::inflate,
            bind = { holder, item ->
                holder.bank.text = item.getString("bank")
                if (item.getInt("otomatis") == 1) {
                    holder.otomatis.text = "Otomatis"
                } else {
                    holder.otomatis.text = "Manual"
                }
                loadImage(
                    item.getString("icon"),
                    holder.icon
                )
            },
            filterPredicate = null
        )
        confPrabayar.getAdapter().onItemClick = { json, holder ->
            bottomDialogUtil = BottomDialogUtil(
                context = this@PrabayarActivity,
                bindingInflater = DetailPrabayarBinding::inflate,
                setupBinding = {
                    provider.text = confPrabayar.getOPerator()
                    customer.text = binding.phone.text.toString().trim()
                    produk.text = json.getString("name")
                    price.text = formatRupiah(json.getString("sale"))
                    keterangan.text = json.getString("desc")
                    kategori.text = json.getString("kategori")
                    harga = json.getInt("sale")
                    balance.text = formatRupiah(balances.toString())
                    if(admins > 0){
                        lnAdmins.visibility = View.VISIBLE
                        admin.text = formatRupiah(admins.toString())
                    }else{
                        lnAdmins.visibility = View.GONE
                    }
                    if(codeTrx > 0){
                        lnAdmins.visibility = View.VISIBLE
                        uniq.text = codeTrx.toString()
                    }else{
                        lnAdmins.visibility = View.GONE
                    }
                    if(bankCode !== "JPay"){
                        lnTotal.visibility = View.VISIBLE
                        totals = harga + admins + codeTrx
                        total.text = formatRupiah(totals.toString())
                    }else{
                        lnTotal.visibility = View.GONE
                    }
                    isBalance.setOnClickListener {
                        toggleBank(isBalance, method, icon,lnAdmins)
                    }

                    lifecycleScope.launch {
                        val bank = getBank()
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
                        bankAdapter.updateDataFromJsonArray(bankArray)
                        listBank.apply {
                            adapter = bankAdapter
                            layoutManager = LinearLayoutManager(this@PrabayarActivity)
                        }
                    }

                    lnSelect.setOnClickListener {
                        lnSelect.visibility = View.GONE
                        listBank.visibility = View.VISIBLE
                    }
                    bankAdapter.onItemClick = { item, holder ->
                        if(isBalances){
                            toggleBank(isBalance, method, icon,lnAdmin)
                        }
                        bankCode = item.getString("code")
                        bankName = item.getString("bank")
                        method.text = item.getString("bank")
                        loadImage(

                            item.getString("icon"), icon
                        )
                        lnSelect.visibility = View.VISIBLE
                        listBank.visibility = View.GONE
                        lnAdmins.visibility = View.VISIBLE
                        codeTrx = Random.nextInt(200, 500)
                        if (item.getString("bank") == "QRIS DINAMIS") {
                            admins = ceil(harga * 1.0 / 100).toInt()
                        } else {
                            admins = item.getInt("admin")
                        }
                        totals = harga + admins + codeTrx
                        admin.text = formatRupiah(admins.toString())
                        uniq.text = codeTrx.toString()
                        total.text = formatRupiah(totals.toString())
                        bankArray = JSONArray()
                    }
                    submit.setOnClickListener {
                        lifecycleScope.launch {
                            if (bankCode.isEmpty()) {
                                showToast("Pilih Metode Pembayaran", false)
                                return@launch
                            }
                            if(bankCode != "JPay" && bankCode != "QRIS" && totals < 10000){
                                showToast(
                                    "Untuk nominal dibawah 10.000 silahkan pergunakan Qris atau Japripay untuk metode pembayaran nya",
                                    false)
                                return@launch
                            }
                            submit.apply {
                                isEnabled = false
                                setBackgroundResource(R.drawable.btn_pink)
                                text = "Loading...."
                                setTextColor(ContextCompat.getColor(context, R.color.red))
                            }
                            val response = trxPrabayar(
                                productCode=json.getString("code"),
                                customer= binding.phone.text.toString().trim(),
                                produk = json.getString("name"),
                                price= json.getString("sale"),
                                uniq = codeTrx.toString(),
                                admin = admins.toString(),
                                total= totals.toString(),
                                category=json.getString("kategori"),
                                bankCode = bankCode,
                                bankName = bankName
                            )
                            Log.d("responsePrabayar",response.toString())

                            if(response.isNull("data")){
                                showToast("Terjadi Kesalahan, Silahkan Coba Lagi", false)
                                submit.apply {
                                    isEnabled = true
                                    setBackgroundResource(R.drawable.btn_gradient)
                                    text = "Submit"
                                    setTextColor(ContextCompat.getColor(context, R.color.white))
                                }
                                return@launch
                            }
                            val data = response.getJSONObject("data")
                            if (response.getInt("code") == 200) {
                                bottomDialogUtil.dismiss()
                                val intent = Intent(
                                    this@PrabayarActivity,
                                    InvoiceActivity::class.java
                                )
                                if(!data.getBoolean("payment")){
                                    intent.putExtra("type","payment")
                                }else{
                                    intent.putExtra("type","done")
                                }
                                intent.putExtra("invoice",data.getString("invoice"))
                                intent.putExtra("category","ppob")
                                startActivity(intent)
                            } else {
                                showToast("Terjadi Kesalahan, Silahkan Coba Lagi", false)
                            }
                            submit.apply {
                                isEnabled = true
                                setBackgroundResource(R.drawable.btn_gradient)
                                text = "Submit"
                                setTextColor(ContextCompat.getColor(context, R.color.white))
                            }
                        }
                    }
                },
                bindingAction = {

                }
            )
            bottomDialogUtil.show()
        }
    }
    fun toggleBank(isBalance: ImageView, method: TextView, icon: ImageView,lnAdmins: LinearLayout){
        isBalances = !isBalances
        if (isBalances) {
            if (balances < harga) {
                showToast("Saldo anda tidak mencukupi", false)
                return@toggleBank
            } else {
                isBalance.setImageResource(R.drawable.selected)
                method.text = "Pilih Metode Pembayaran"
                icon.setImageResource(R.drawable.ic_bank)
                bankCode = "JPay"
                bankName = "JapriPay"
                admins = 0
                codeTrx = 0
                totals = harga
                lnAdmins.visibility = View.GONE
            }
        } else {
            isBalance.setImageResource(R.drawable.unselect)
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
                    if (number.startsWith("62")) {
                        number = number.replaceFirst("62", "0")
                    }
                    loadData(number)
                }
                cursor?.close()
            }
        }

    fun loadData(number: String) {
        binding.phone.setText(number)
        when (type) {
            "pulsa" -> {
                operator = getOperator(number,binding.operator)
            }

            "data" -> {
                operator = getOperator(number,binding.operator)
            }
            "token" -> {
                operator = "PLN"
            }
            "money" -> {
                operator = ""
            }
        }
        confPrabayar.setOprator(operator)
    }

    fun setupView() {
        when (type) {
            "pulsa" -> {
                confPrabayar.confPulsa()
            }

            "data" -> {
                confPrabayar.confData()
            }

            "token" -> {
                confPrabayar.confToken()
            }

            "money" -> {
                confPrabayar.confEmoney()
            }
        }
    }
}