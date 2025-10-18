package com.versi05.japripay.invoice

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.versi05.japripay.R
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentInvoiceOrderBinding
import com.versi05.japripay.databinding.FragmentInvoicePpobBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.libs.TextUtils.formatIso
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.libs.ViewUtils.getBitmapFromView
import com.versi05.japripay.libs.ViewUtils.openPdfFile
import com.versi05.japripay.libs.ViewUtils.saveBitmapAsPdf
import com.versi05.japripay.libs.ViewUtils.saveBitmapToCache
import com.versi05.japripay.libs.ViewUtils.shareImage
import com.versi05.japripay.rest.TransactionServer.getTrxPrabayar
import kotlinx.coroutines.launch


class InvoiceOrderFragment : Fragment() {
    private var invoice: String? = null
    private lateinit var myContext : Context
    private lateinit var binding: FragmentInvoiceOrderBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            invoice = it.getString("invoice")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentInvoiceOrderBinding.inflate(layoutInflater,container,false)
        myContext = context ?: return binding.root
        binding.btnHome.setOnClickListener {
            startActivity(Intent(myContext, HomeActivity::class.java))
        }
        binding.btnHomeTwo.setOnClickListener {
            startActivity(Intent(myContext, HomeActivity::class.java))
        }
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = myContext.getTrxPrabayar(invoice!!)
            val parts = invoice.toString().split("-")
            val idTrx = parts.getOrNull(2) ?: parts.getOrNull(1) ?: ""
            binding.status.visibility = View.VISIBLE
            when (data.getInt("status")) {
                0 -> {
                    binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
                    binding.status.text = "Pending"
                    binding.lnSerial.visibility = View.GONE
                }
                1 -> {
                    binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.green))
                    binding.status.text = "Berhasil"
                    binding.serial.text = data.getString("serial")
                    binding.lnButton.visibility = View.VISIBLE
                    binding.btnHomeTwo.visibility = View.GONE
                    binding.share.setOnClickListener {
                        binding.lnButton.visibility = View.INVISIBLE
                        binding.root.post {
                            val bitmap = getBitmapFromView(binding.root)
                            val uri = myContext.saveBitmapToCache(bitmap)
                            myContext.shareImage(uri)
                            binding.lnButton.visibility = View.VISIBLE
                        }

                    }

                    binding.download.setOnClickListener {
                        binding.lnButton.visibility = View.INVISIBLE
                        binding.root.post {
                            val bitmap = getBitmapFromView(binding.root)
                            val file = myContext.saveBitmapAsPdf(bitmap, idTrx)
                            myContext.openPdfFile(file)
                            binding.lnButton.visibility = View.VISIBLE
                        }
                    }
                }
                2 -> {
                    binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.red))
                    binding.status.text = "Gagal"
                    binding.lnSerial.visibility = View.GONE
                }
            }

            binding.invoice.text = "#$idTrx"
            binding.bank.text = data.getString("bank_name")
            binding.produk.text = data.getString("produk")
            binding.tanggal.text = formatIso(data.getString("created_at"))
            binding.harga.text = formatRupiah(data.getString("amount"))
            binding.admin.text = formatRupiah(data.getString("admin"))
            binding.total.text = formatRupiah(data.getString("total"))
            binding.ongkir.text = formatRupiah(data.getString("ongkir"))
            binding.reffId.text = data.getString("serial")
        }
        return binding.root
    }
}