package com.versi05.japripay.shop.fragment

import android.content.Context
import android.health.connect.datatypes.DataOrigin
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request.Method
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.android.datatransport.runtime.Destination
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.databinding.FragmentOngkirBinding
import com.versi05.japripay.databinding.ItemKurirBinding
import com.versi05.japripay.libs.TextUtils.formatRupiah
import com.versi05.japripay.service.SupabaseUtils.getCourierRatesWithLogo
import com.versi05.japripay.service.SupabaseUtils.saveOngkirAndCourierRates
import com.versi05.japripay.service.SupabaseUtils.showDataSender
import io.github.jan.supabase.auth.providers.Google
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.toString


class OngkirFragment : BottomSheetDialogFragment() {
    private var origin: String? = null
    private var destination: String? = null
    private lateinit var baseAdapter: BaseAdapter<ItemKurirBinding>
    private lateinit var binding: FragmentOngkirBinding
    private lateinit var myContext: Context
    var onItemClick: ((json: JSONObject) -> Unit)? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        origin = arguments?.getString("origin")
        destination = arguments?.getString("destination")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        baseAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemKurirBinding::inflate,
            bind = {bind,json->
                bind.name.text = json.getString("layanan")
                bind.duration.text = json.getString("duration")
                bind.price.text = formatRupiah(json.getString("tarif"))
                bind.description.text = json.getString("description")
                myContext.loadImage(json.getString("logo"),bind.logo)
            }
        )
        binding.listOngkir.apply {
            adapter = baseAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
        baseAdapter.onItemClick = {json,holder->
            onItemClick?.invoke(json)
            dismiss()
        }
        lifecycleScope.launch {
            val cek = showDataSender(origin.toString(),destination.toString())
            if(cek.toString().toInt() == 0){
                loadCost(origin.toString(),destination.toString())
                Log.d("cekOrigin","Load data ke pihak ketiga")
            }else{
                val json = getCourierRatesWithLogo(origin.toString(), destination.toString())
                baseAdapter.updateDataFromJsonArray(json)
                binding.loading.visibility = GONE
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOngkirBinding.inflate(layoutInflater, container, false)
        myContext = context ?: return binding.root
        return binding.root
    }



    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    suspend fun loadCost(origin: String,destination: String) {
        val payload = JSONObject()
        val item = JSONArray()

        val itemObject = JSONObject()
        itemObject.put("weight", 1000)
        itemObject.put("quantity", 1)
        itemObject.put("value", 1)
        item.put(itemObject)

        payload.put("origin_postal_code", origin)
        payload.put("destination_postal_code", destination)
        payload.put(
            "couriers",
            "gojeg,grab,sicepat,tiki,jne,jnt,ninja,lion,idexpress,sentralcargo-land,jnt-ez"
        )
        payload.put("items", item)
        val requestQueue = Volley.newRequestQueue(myContext)
        val request = object : JsonObjectRequest(
            Method.POST,
            "https://api.biteship.com/v1/rates/couriers",
            payload,
            { response ->
                lifecycleScope.launch {
                    val pricing = response.getJSONArray("pricing")
                    saveOngkirAndCourierRates(origin, destination, pricing,{
                        lifecycleScope.launch {
                            val json = getCourierRatesWithLogo(origin, destination)
                            baseAdapter.updateDataFromJsonArray(json)
                            binding.loading.visibility = GONE
                        }
                    })
                }

            },
            { error ->

            }
        ) {
            override fun getHeaders(): Map<String, String> {
                return mapOf(
                    "Content-Type" to "application/json",
                    "Authorization" to "biteship_live.eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJuYW1lIjoiSmFwcmlwYXkiLCJ1c2VySWQiOiI2ODQ0NDgzZmZlN2ZhNjAwMTNiZWFlOWYiLCJpYXQiOjE3NTM3NjY1MDB9.-1c80YV3ys63iNpPe2EIgGpQ45oSrLToWMTkOsiKaOQ",
                )
            }
        }
        request.retryPolicy = DefaultRetryPolicy(
            5000,
            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )
        requestQueue.add(request)
    }
}