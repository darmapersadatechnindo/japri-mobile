package com.versi05.japripay.video

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.util.UnstableApi
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.databinding.ActivityViewBinding
import org.json.JSONArray
import org.json.JSONObject

class ViewActivity : BaseActivity() {
    lateinit var binding: ActivityViewBinding

    @UnstableApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        val json = getJsonFromApi()
        ShortsPlayerHelper.init(
            context = this,
            lifecycleOwner = this,
            recyclerView = binding.listVideo,
            jsonArray = json
        )
    }
    private fun jo(vararg p: Pair<String, Any?>) = JSONObject().apply {
        p.forEach { put(it.first, it.second) }
    }

    private fun getJsonFromApi(): JSONArray = JSONArray().apply {
        put(jo(
            "id" to 1,
            "url" to "${BuildConfig.HOST_URL}video/video_1.mp4",
            "title" to "Video 1 – Kucing & Api Unggun",
            "description" to "Kucing oranye masak di hutan, kangguru putih nonton dari kandang."
        ))
        put(jo(
            "id" to 2,
            "url" to "${BuildConfig.HOST_URL}video/video_2.mp4",
            "title" to "Video 2 – Jalan di Kebun",
            "description" to "POV jalan pagi lewat kebun dengan kabut tipis."
        ))
        put(jo(
            "id" to 3,
            "url" to "${BuildConfig.HOST_URL}video/video_3.mp4",
            "title" to "Video 3 – Sunrise di Pantai",
            "description" to "Sunrise vertikal 9:16, ombak kecil, vibe chill."
        ))
    }

}