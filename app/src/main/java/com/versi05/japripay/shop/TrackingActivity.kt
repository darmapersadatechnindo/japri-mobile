package com.versi05.japripay.shop

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request.Method
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.ActivityTrackingBinding
import com.versi05.japripay.databinding.ItemHistoryBinding
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.rest.TransactionServer.setFinish
import com.versi05.japripay.service.SupabaseUtils.selectCouriers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TrackingActivity : BaseActivity() {
    private lateinit var binding: ActivityTrackingBinding
    private lateinit var baseAdapter: BaseAdapter<ItemHistoryBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.lnBack.setOnClickListener {
            finish()
        }
        val image = intent.getStringExtra("image").toString()
        val kurir = intent.getStringExtra("kurir").toString()
        val resi = intent.getStringExtra("resi").toString()
        val code = intent.getStringExtra("code").toString()
        loadImage(image, binding.images, isCircleTop = false, isCircle = true)
        binding.resi.text = resi
        binding.kurir.text = kurir
        baseAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemHistoryBinding::inflate,
            bind = { bind, json ->
                bind.tanggal.text = json.getString("formatted_time")
                val titleCase = formatNote(json.getString("note"))
                bind.keterangan.text = titleCase
                if (json.getBoolean("is_last")) {
                    val color = ContextCompat.getColor(this, R.color.blue)
                    bind.tanggal.setTextColor(color)
                    bind.keterangan.setTextColor(color)
                }
            }
        )
        lifecycleScope.launch {
            val cache = getTrackingCache(resi)
            if (cache != null) {
                Log.d("tracking", "Menggunakan cache")
                val json = JSONObject(cache)
                parseResponse(json)
            } else {
                getRequest(resi, code) // ini akan simpan cache
            }
        }
        binding.listTrack.apply {
            adapter = baseAdapter
            layoutManager = LinearLayoutManager(this@TrackingActivity)
        }
        binding.buttonFinish.setOnClickListener {
            lifecycleScope.launch {
                val response = setFinish(resi)
                if(response.getInt("code") == 200){
                    showToast("Pesanan telah selesai",true)
                    startActivity(Intent(this@TrackingActivity, HomeActivity::class.java))
                }
            }
        }
    }

    fun formatNote(rawNote: String): SpannableString {
        val regex = Regex("""\[(.*?)\]""")
        val matches = regex.findAll(rawNote)

        val addresses = matches.map { it.groupValues[1] }.toList()

        val titlePart = rawNote.split("[")[0].trim().lowercase()
            .replaceFirstChar { it.uppercase() }

        val formattedAddresses = addresses.joinToString(" - ") { addr ->
            addr.lowercase().split(" ").joinToString(" ") {
                it.replaceFirstChar { c -> c.uppercaseChar() }
            }
        }
        val fullText = "$titlePart\n$formattedAddresses"
        val spannable = SpannableString(fullText)
        spannable.setSpan(
            StyleSpan(Typeface.BOLD),
            0,
            titlePart.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        return spannable
    }


    suspend fun getRequest(resi: String, code: String) {
        val requestQueue = Volley.newRequestQueue(this)
        val request = object : StringRequest(
            Method.GET,
            "https://api.biteship.com/v1/trackings/${resi}/couriers/${code}",
            { response ->
                val json = JSONObject(response.toString())
                val origin = json.getJSONObject("origin")
                val destination = json.getJSONObject("destination")
                binding.namaPengirim.text = origin.getString("contact_name")
                val addressOrigin =
                    origin.getString("address").lowercase().split(" ").joinToString(" ") { word ->
                        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    }
                binding.alamatPengirim.text = addressOrigin
                binding.namaPenerima.text = destination.getString("contact_name")
                val addressDestination =
                    destination.getString("address").lowercase().split(" ").joinToString(" ") { word ->
                        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    }
                binding.alamatPenerima.text = addressDestination

                val history = json.getJSONArray("history")
                val array = sortAndFormatHistoryCompat(history)
                saveTrackingCache( resi, json.toString())
                baseAdapter.updateDataFromJsonArray(array)
            },
            { error ->
                Log.e("Volley", "Error: ${error.message}")
            }
        ) {
            override fun getHeaders(): Map<String, String> {
                return mapOf(
                    "Authorization" to "biteship_live.eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJuYW1lIjoiSmFwcmlwYXkiLCJ1c2VySWQiOiI2ODQ0NDgzZmZlN2ZhNjAwMTNiZWFlOWYiLCJpYXQiOjE3NTM3NjY1MDB9.-1c80YV3ys63iNpPe2EIgGpQ45oSrLToWMTkOsiKaOQ"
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

    fun sortAndFormatHistoryCompat(historyJson: JSONArray): JSONArray {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
        val outputTimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val outputDateFormat = SimpleDateFormat("dd MMM", Locale("id"))

        inputFormat.timeZone = TimeZone.getTimeZone("GMT")

        val today = Calendar.getInstance()

        val list = mutableListOf<JSONObject>()
        for (i in 0 until historyJson.length()) {
            list.add(historyJson.getJSONObject(i))
        }

        list.sortByDescending {
            val updatedAt = it.getString("updated_at")
            inputFormat.parse(updatedAt)
        }

        val output = JSONArray()
        for ((index, item) in list.withIndex()) {
            val updatedAt = inputFormat.parse(item.getString("updated_at")) ?: continue

            val itemCal = Calendar.getInstance()
            itemCal.time = updatedAt

            val sameDay = itemCal.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                    && itemCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)

            val formattedTime = if (sameDay) {
                outputTimeFormat.format(updatedAt)
            } else {
                "${outputDateFormat.format(updatedAt)}\n${outputTimeFormat.format(updatedAt)}"
            }
            if (index == 0) {
                item.put("is_last", true)
            } else {
                item.put("is_last", false)
            }
            item.put("formatted_time", formattedTime)
            output.put(item)
        }

        return output
    }
    fun saveTrackingCache(resi: String, data: String) {
        val prefs = getSharedPreferences("tracking_cache", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        editor.putString("cache_$resi", data)
        editor.putString("cache_date_$resi", today)
        editor.apply()
    }

    fun getTrackingCache(resi: String): String? {
        val prefs = getSharedPreferences("tracking_cache", Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastDate = prefs.getString("cache_date_$resi", null)
        return if (lastDate == today) prefs.getString("cache_$resi", null) else null
    }
    fun parseResponse(json: JSONObject) {
        val origin = json.getJSONObject("origin")
        val destination = json.getJSONObject("destination")

        binding.namaPengirim.text = origin.getString("contact_name")
        val addressOrigin = origin.getString("address").lowercase().split(" ")
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercaseChar() } }
        binding.alamatPengirim.text = addressOrigin

        binding.namaPenerima.text = destination.getString("contact_name")
        val addressDestination = destination.getString("address").lowercase().split(" ")
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercaseChar() } }
        binding.alamatPenerima.text = addressDestination

        val history = json.getJSONArray("history")
        val array = sortAndFormatHistoryCompat(history)
        baseAdapter.updateDataFromJsonArray(array)
    }

}