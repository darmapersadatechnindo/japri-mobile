package com.versi05.japripay.invoice

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.versi05.japripay.R
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentInvoicePaymentBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.libs.TextUtils.formatIso
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.PrimaryServer.getConfig
import com.versi05.japripay.rest.TransactionServer.getTopUp
import com.versi05.japripay.rest.TransactionServer.getTrxPrabayar
import kotlinx.coroutines.launch


class InvoicePaymentFragment : Fragment() {
    private var invoice: String? = null
    private lateinit var myContext : Context
    private lateinit var binding: FragmentInvoicePaymentBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        invoice = arguments?.getString("invoice")
    }
    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentInvoicePaymentBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.back.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        val regex = invoice.toString().split("-")
        if(regex[0] == "pra"){
            binding.title.text = "Bayar Transaksi"
            viewTransaction()
        }else if(regex[0] == "order"){
            binding.title.text = "Bayar Pesanan"
            viewTransaction()
        }else{
            binding.title.text = "Bayar TopUp"
            viewTopUp()
        }
        binding.btnHome.setOnClickListener {
            startActivity(Intent(myContext, HomeActivity::class.java))
        }
        return binding.root
    }
    @SuppressLint("SetTextI18n")
    fun viewTransaction(){
        lifecycleScope.launch {
            myContext = context ?: return@launch
            binding.lnProduk.visibility = View.VISIBLE
            val data = myContext.getTrxPrabayar(invoice!!)
            val status = data.getInt("pay")
            if (status == 0) {
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
                binding.status.text = "PENDING"
            } else {
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.green))
                binding.status.text = "BERHASIL"
            }
            if(data.getInt("ongkir") > 0){
                binding.lnOngkir.visibility = VISIBLE
            }else{
                binding.lnOngkir.visibility = GONE
            }
            binding.ongkir.text = formatRupiah(data.getString("ongkir"))
            binding.produk.text = data.getString("produk")
            binding.tanggal.text = formatIso(data.getString("created_at"))
            binding.amount.text = formatRupiah(data.getString("amount"))
            binding.admin.text = formatRupiah(data.getString("admin"))
            binding.uniq.text = formatRupiah(data.getString("uniq"))
            binding.total.text = formatRupiah(data.getString("total"))

            val qrisCode = data.getString("qris")
            if (qrisCode != "null") {
                binding.payment.text = "Scan QRIS Dibawah Ini"
                binding.lnBank.visibility = View.GONE
                binding.qrcode.visibility = View.VISIBLE
                Glide.with(myContext).load(qrisCode).into(binding.qrcode)
            } else {
                val bank = data.getString("bank_name")
                val noRek = data.getString("no_rekening")
                val atasNama = data.getString("atas_nama")

                binding.payment.text = "Transfer $bank"
                binding.lnBank.visibility = View.VISIBLE
                binding.qrcode.visibility = View.GONE
                binding.bank.text = bank
                binding.noRek.text = noRek
                binding.atasNama.text = atasNama

                binding.noRek.setOnClickListener {
                    copyToClipboard(noRek, "Nomor Rekening Berhasil Disalin")
                }
            }

            binding.total.setOnClickListener {
                copyToClipboard(data.getString("total"), "Total Pembayaran Berhasil Disalin")
            }

            val configs = myContext.getConfig()
            binding.callCs.setOnClickListener {
                val nomorWa = configs.getString("wa_cs")
                val pesan = "Halo admin, saya mau konfirmasi untuk topup saldo dengan invoice *$invoice* sebesar *${formatRupiah(data.getString("total"))}*"
                val url = "https://wa.me/$nomorWa?text=${Uri.encode(pesan)}"

                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.data = url.toUri()
                    startActivity(intent)
                } catch (_: Exception) {
                    myContext.showToast("WhatsApp tidak ditemukan", false)
                }
            }
        }
    }
    @SuppressLint("SetTextI18n")
    fun viewTopUp(){
        lifecycleScope.launch {
            myContext = context ?: return@launch
            binding.lnProduk.visibility = View.GONE
            val data = myContext.getTopUp(invoice!!)
            val status = data.getInt("status")
            if (status == 0) {
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
                binding.status.text = "PENDING"
            } else {
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.green))
                binding.status.text = "BERHASIL"
            }
            binding.tanggal.text = formatIso(data.getString("created_at"))
            binding.amount.text = formatRupiah(data.getString("amount"))
            binding.admin.text = formatRupiah(data.getString("admin"))
            binding.uniq.text = formatRupiah(data.getString("uniq"))
            binding.total.text = formatRupiah(data.getString("total"))

            val qrisCode = data.getString("qrisCode")
            if (qrisCode.isNotEmpty()) {
                binding.payment.text = "Scan QRIS Dibawah Ini"
                binding.lnBank.visibility = View.GONE
                binding.qrcode.visibility = View.VISIBLE
                Glide.with(myContext).load(qrisCode).into(binding.qrcode)
            } else {
                val bank = data.getString("bank")
                val noRek = data.getString("number")
                val atasNama = data.getString("atas_nama")

                binding.payment.text = "Transfer $bank"
                binding.lnBank.visibility = View.VISIBLE
                binding.qrcode.visibility = View.GONE
                binding.bank.text = bank
                binding.noRek.text = noRek
                binding.atasNama.text = atasNama

                binding.noRek.setOnClickListener {
                    copyToClipboard(noRek, "Nomor Rekening Berhasil Disalin")
                }
            }

            binding.total.setOnClickListener {
                copyToClipboard(data.getString("total"), "Total Pembayaran Berhasil Disalin")
            }

            val configs = myContext.getConfig()
            binding.callCs.setOnClickListener {
                val nomorWa = configs.getString("wa_cs")
                val pesan = "Halo admin, saya mau konfirmasi untuk topup saldo dengan invoice *$invoice* sebesar *${formatRupiah(data.getString("total"))}*"
                val url = "https://wa.me/$nomorWa?text=${Uri.encode(pesan)}"

                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.data = url.toUri()
                    startActivity(intent)
                } catch (_: Exception) {
                    myContext.showToast("WhatsApp tidak ditemukan", false)
                }
            }
        }
    }
    private fun copyToClipboard(text: CharSequence, message: String) {
        val clipboard = myContext.getSystemService(Context.CLIPBOARD_SERVICE)
                as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("label", text)
        clipboard.setPrimaryClip(clip)
        myContext.showToast(message, true)
    }
}