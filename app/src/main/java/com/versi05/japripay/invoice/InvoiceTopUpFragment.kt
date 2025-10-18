package com.versi05.japripay.invoice

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentCardBinding
import com.versi05.japripay.databinding.FragmentInvoiceTopUpBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.libs.TextUtils.formatIso
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.rest.PrimaryServer.getConfig
import com.versi05.japripay.rest.TransactionServer.getTopUp
import kotlinx.coroutines.launch

class InvoiceTopUpFragment : Fragment() {
    private lateinit var binding: FragmentInvoiceTopUpBinding
    private var invoice: String? = null
    private lateinit var myContext: Context
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        invoice = arguments?.getString("invoice")
    }
    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentInvoiceTopUpBinding.inflate(inflater, container, false)
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = myContext.getTopUp(invoice.toString())
            val status = data.getInt("status")
            if (status == 0) {
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
                binding.status.text = "PENDING"
            } else {
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.green))
                binding.status.text = "BERHASIL"
            }
            binding.produk.text = "Saldo Japri Pay"
            binding.tanggal.text = formatIso(data.getString("created_at"))
            binding.amount.text = formatRupiah(data.getString("amount"))
            binding.admin.text = formatRupiah(data.getString("admin"))
            binding.uniq.text = formatRupiah(data.getString("uniq"))
            binding.total.text = formatRupiah(data.getString("total"))
            binding.reffId.text = data.getString("reff_id")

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
        binding.btnHome.setOnClickListener {
            startActivity(Intent(myContext, HomeActivity::class.java))
        }
        return binding.root
    }
}