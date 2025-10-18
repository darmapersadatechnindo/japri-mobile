package com.versi05.japripay.profil.fragment

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationServices
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.FragmentAlamatBinding
import com.versi05.japripay.libs.TextUtils.setRequiredLabel
import com.versi05.japripay.rest.PrimaryServer.getMember
import com.versi05.japripay.rest.PrimaryServer.insertAddress
import com.versi05.japripay.rest.PrimaryServer.updateAddress
import com.versi05.japripay.service.SupabaseUtils.showDataDistricts
import com.versi05.japripay.service.SupabaseUtils.showDataPostalCode
import com.versi05.japripay.service.SupabaseUtils.showDataProvince
import com.versi05.japripay.service.SupabaseUtils.showDataRegency
import com.versi05.japripay.service.SupabaseUtils.showDataVillages
import kotlinx.coroutines.launch
import org.json.JSONObject


class AlamatFragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentAlamatBinding
    var isSpinnerProvince = false
    var isSpinnerKabupaten = false
    var isSpinnerKecamatan = false
    var isSpinnerKelurahan = false
    var provinsi = ""
    var kabupaten = ""
    var kecamatan = ""
    var kelurahan = ""
    private lateinit var myContext : Context
    var onSubmit: (() -> Unit)? = null

    var data: JSONObject? = null
    private var editMode = false

    private var preProvinsiName: String? = null
    private var preKabupatenName: String? = null
    private var preKecamatanName: String? = null
    private var preKelurahanName: String? = null
    private var preId: Int? = 0
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAlamatBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.labelAlamat.setRequiredLabel("Alamat Lengkap")
        binding.labelName.setRequiredLabel("Nama Alamat")
        binding.labelProvinsi.setRequiredLabel("Provinsi")
        binding.labelKabupaten.setRequiredLabel("Kabupaten")
        binding.labelKecamatan.setRequiredLabel("Kecamatan")
        binding.labelKelurahan.setRequiredLabel("kelurahan")
        binding.labelKodePos.setRequiredLabel("Kode Pos")

        data?.let { json ->
            editMode = true
            binding.name.setText(json.optString("name"))
            binding.address.setText(json.optString("alamat"))
            binding.kodePos.text =json.optString("kodePos")
            binding.latitude.text = json.optString("latitude")
            binding.longitude.text = json.optString("longitude")

            preProvinsiName = json.optString("provinsi")
            preKabupatenName = json.optString("kabupaten")
            preKecamatanName = json.optString("kecamatan")
            preKelurahanName = json.optString("kelurahan")
            preId = json.optInt("id")
        }
        getLastLocation()
        showProvince(preselectName = preProvinsiName)
        binding.submit.setOnClickListener {
            if (provinsi.isEmpty()
                || kabupaten.isEmpty()
                || kecamatan.isEmpty()
                || kelurahan.isEmpty()
                || binding.name.text.toString().isEmpty()
                || binding.address.text.toString().isEmpty()
                || binding.kodePos.text.toString().isEmpty()) {
                myContext.showToast("Mohon lengkapi data",false)
                return@setOnClickListener
            }else{
                lifecycleScope.launch {
                    myContext = context ?: return@launch
                    val member = myContext.getMember()
                    if(editMode){
                        val id = preId ?: return@launch
                        val response = myContext.updateAddress(id,member.getJSONObject("data").getString("code"),
                            binding.name.text.toString(),binding.address.text.toString(),
                            provinsi,kabupaten,kecamatan,kelurahan,binding.kodePos.text.toString(),
                            binding.latitude.text.toString(),binding.longitude.text.toString())
                        if(response.getInt("code") == 200){
                            myContext.showToast("Alamat berhasil ditambahkan",true)

                        }else{
                            myContext.showToast("Alamat gagal ditambahkan",false)
                        }
                    }else{
                        val response = myContext.insertAddress(member.getJSONObject("data").getString("code"),
                            binding.name.text.toString(),binding.address.text.toString(),
                            provinsi,kabupaten,kecamatan,kelurahan,binding.kodePos.text.toString(),
                            binding.latitude.text.toString(),binding.longitude.text.toString())
                        if(response.getInt("code") == 200){
                            myContext.showToast("Alamat berhasil ditambahkan",true)

                        }else{
                            myContext.showToast("Alamat gagal ditambahkan",false)
                        }
                    }


                    onSubmit?.invoke()
                    dismiss()

                }
            }
        }
        binding.cancle.setOnClickListener {
            dismiss()
        }
        return binding.root
    }
    fun showProvince(preselectName: String? = null) {
        lifecycleScope.launch {
            val dataProvince = showDataProvince()
            val names = MutableList(dataProvince.length()) { i -> dataProvince.getJSONObject(i).getString("name") }
            val ids   = MutableList(dataProvince.length()) { i -> dataProvince.getJSONObject(i).getString("id") }

            val adapter = object : ArrayAdapter<String>(myContext, android.R.layout.simple_spinner_item, names) {
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val v = super.getDropDownView(position, convertView, parent)
                    v.setBackgroundColor(Color.WHITE)
                    (v as TextView).setTextColor(Color.BLACK)
                    return v
                }
            }
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerProvinsi.adapter = adapter

            // Listener normal (untuk user interaction)
            binding.spinnerProvinsi.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    provinsi = names[position]
                    val provId = ids[position]
                    showKabupaten(provId, preselectName = preKabupatenName)
                }
                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

            // PRESELECT kalau edit
            val preIndex = preselectName?.let { names.indexOf(it).takeIf { idx -> idx >= 0 } } ?: -1
            if (preIndex >= 0) {
                // setSelection(false) supaya nggak anim dan aman
                binding.spinnerProvinsi.setSelection(preIndex, false)
                // set state
                provinsi = names[preIndex]
                val provId = ids[preIndex]
                // langsung chain ke kabupaten dengan preselect
                showKabupaten(provId, preselectName = preKabupatenName)
            }
        }
    }
    fun showKabupaten(idProv: String, preselectName: String? = null) {
        lifecycleScope.launch {
            val dataKab = showDataRegency(idProv)
            val names = MutableList(dataKab.length()) { i -> dataKab.getJSONObject(i).getString("name") }
            val ids   = MutableList(dataKab.length()) { i -> dataKab.getJSONObject(i).getString("id") }

            val adapter = object : ArrayAdapter<String>(myContext, android.R.layout.simple_spinner_item, names) {
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val v = super.getDropDownView(position, convertView, parent)
                    v.setBackgroundColor(Color.WHITE)
                    (v as TextView).setTextColor(Color.BLACK)
                    return v
                }
            }
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerKabupaten.adapter = adapter

            binding.spinnerKabupaten.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    kabupaten = names[position]
                    val kabId = ids[position]
                    showKecamatan(kabId, preselectName = preKecamatanName)
                }
                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

            val preIndex = preselectName?.let { names.indexOf(it).takeIf { idx -> idx >= 0 } } ?: -1
            if (preIndex >= 0) {
                binding.spinnerKabupaten.setSelection(preIndex, false)
                kabupaten = names[preIndex]
                val kabId = ids[preIndex]
                showKecamatan(kabId, preselectName = preKecamatanName)
            }
        }
    }
    fun showKecamatan(idKab: String, preselectName: String? = null) {
        lifecycleScope.launch {
            val dataKec = showDataDistricts(idKab)
            val names = MutableList(dataKec.length()) { i -> dataKec.getJSONObject(i).getString("name") }
            val ids   = MutableList(dataKec.length()) { i -> dataKec.getJSONObject(i).getString("id") }

            val adapter = object : ArrayAdapter<String>(myContext, android.R.layout.simple_spinner_item, names) {
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val v = super.getDropDownView(position, convertView, parent)
                    v.setBackgroundColor(Color.WHITE)
                    (v as TextView).setTextColor(Color.BLACK)
                    return v
                }
            }
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerKecamatan.adapter = adapter

            binding.spinnerKecamatan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    kecamatan = names[position]
                    val kecId = ids[position]
                    showKelurahan(kecId, preselectName = preKelurahanName)
                }
                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

            val preIndex = preselectName?.let { names.indexOf(it).takeIf { idx -> idx >= 0 } } ?: -1
            if (preIndex >= 0) {
                binding.spinnerKecamatan.setSelection(preIndex, false)
                kecamatan = names[preIndex]
                val kecId = ids[preIndex]
                showKelurahan(kecId, preselectName = preKelurahanName)
            }
        }
    }
    fun showKelurahan(idKec: String, preselectName: String? = null) {
        lifecycleScope.launch {
            val dataKel = showDataVillages(idKec)
            val names = MutableList(dataKel.length()) { i -> dataKel.getJSONObject(i).getString("name") }
            val ids   = MutableList(dataKel.length()) { i -> dataKel.getJSONObject(i).getString("id") }

            val adapter = object : ArrayAdapter<String>(myContext, android.R.layout.simple_spinner_item, names) {
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val v = super.getDropDownView(position, convertView, parent)
                    v.setBackgroundColor(Color.WHITE)
                    (v as TextView).setTextColor(Color.BLACK)
                    return v
                }
            }
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerKelurahan.adapter = adapter

            binding.spinnerKelurahan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    kelurahan = names[position]
                    showPostalCode(kelurahan) // pakai name seperti implementasimu
                }
                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

            val preIndex = preselectName?.let { names.indexOf(it).takeIf { idx -> idx >= 0 } } ?: -1
            if (preIndex >= 0) {
                binding.spinnerKelurahan.setSelection(preIndex, false)
                kelurahan = names[preIndex]
                showPostalCode(kelurahan)
            }
        }
    }
    fun showPostalCode(village: String){
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val postalcode = showDataPostalCode(provinsi,kabupaten,kecamatan,village)
            binding.kodePos.text = postalcode

        }
    }
    private fun getLastLocation() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        if (ActivityCompat.checkSelfPermission(myContext, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    val latitude = location.latitude
                    val longitude = location.longitude
                    binding.latitude.text = latitude.toString()
                    binding.longitude.text = longitude.toString()
                }
            }
    }
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}