package com.versi05.japripay.profil.fragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentListAlamatBinding
import com.versi05.japripay.databinding.ItemAlamatBinding
import com.versi05.japripay.rest.PrimaryServer.deleteAddress
import com.versi05.japripay.rest.PrimaryServer.getMember
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject


class ListAlamatFragment : Fragment() {

    private lateinit var binding: FragmentListAlamatBinding
    private lateinit var addressAdapter: BaseAdapter<ItemAlamatBinding>
    private lateinit var myContext: Context

    // state lokal buat optimistik update
    private val addressList = mutableListOf<JSONObject>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentListAlamatBinding.inflate(inflater, container, false)
        myContext = requireContext()

        binding.submit.setOnClickListener {
            val dialog = AlamatFragment()
            dialog.onSubmit = {
                // setelah tambah alamat, refresh data
                getData()
            }
            dialog.show(parentFragmentManager, "AddAlamat")
        }

        addressAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemAlamatBinding::inflate,
            bind = { bind, item ->
                val provinsi = capitalizeWords(item.optString("provinsi"))
                val kabupaten = capitalizeWords(item.optString("kabupaten"))
                val kecamatan = capitalizeWords(item.optString("kecamatan"))
                val kelurahan = capitalizeWords(item.optString("kelurahan"))
                val alamat = capitalizeWords(item.optString("alamat"))
                val kodePos = item.optString("kodePos")

                val alamatLengkap = "$alamat, Kel. $kelurahan, Kec. $kecamatan, $kabupaten, $provinsi $kodePos"

                bind.name.text = item.optString("name")
                bind.address.text = alamatLengkap

                bind.trash.setOnClickListener {
                    val id = item.optInt("id")
                    deleteAddressOptimistic(id)
                }
                bind.edit.setOnClickListener {
                    val dialog = AlamatFragment()
                    dialog.onSubmit = {
                        getData()
                    }
                    dialog.data = item
                    dialog.show(parentFragmentManager, "EditAlamat")
                }
            },
            filterPredicate = null
        )

        binding.listAlamat.apply {
            adapter = addressAdapter
            layoutManager = LinearLayoutManager(myContext)
            setHasFixedSize(true)
        }

        getData()
        return binding.root
    }

    private fun getData() {
        lifecycleScope.launch {
            try {
                val data = myContext.getMember()
                val arr = data.getJSONArray("address")
                addressList.clear()
                for (i in 0 until arr.length()) {
                    addressList.add(arr.getJSONObject(i))
                }
                addressAdapter.updateDataFromJsonArray(arr)
            } catch (e: Exception) {
                toast("Gagal memuat alamat: ${e.message}")
            }
        }
    }

    private fun deleteAddressOptimistic(id: Int) {
        // cari index
        val idx = addressList.indexOfFirst { it.optInt("id") == id }
        if (idx == -1) return
        addressList.removeAt(idx)
        addressAdapter.updateDataFromJsonArray(JSONArray(addressList))

        lifecycleScope.launch {
            try {
                val response = myContext.deleteAddress(id)
                val code = response.getInt("code")
                if (code == 200) {
                   myContext.showToast("Alamat dihapus",true)
                } else {
                    myContext.showToast("Gagal hapus (code $code). Mengembalikan data…",false)
                    getData()
                }
            } catch (e: Exception) {
                myContext.showToast("Error hapus: ${e.message}. Mengembalikan data…",false)
                toast("Error hapus: ${e.message}. Mengembalikan data…")
                getData()
            }
        }
    }

    private fun capitalizeWords(input: String): String =
        input.lowercase()
            .split("\\s+".toRegex())
            .joinToString(" ") { w ->
                w.replaceFirstChar { if (it.isLetter()) it.uppercaseChar() else it }
            }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }
}
