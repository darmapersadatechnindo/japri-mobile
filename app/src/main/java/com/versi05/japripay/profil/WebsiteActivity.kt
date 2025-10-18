package com.versi05.japripay.profil

import android.net.http.SslError
import android.os.Bundle
import android.view.View
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.databinding.ActivityWebsiteBinding

class WebsiteActivity : BaseActivity() {
    private lateinit var binding: ActivityWebsiteBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebsiteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.lnBack.setOnClickListener {
            finish()
        }
        val title = intent.getStringExtra("title")
        val url = intent.getStringExtra("url")
        binding.title.text = title

        with(binding.webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            builtInZoomControls = false
        }

        binding.webView.webViewClient = object : WebViewClient() {

            @Suppress("DEPRECATION")
            override fun onReceivedError(
                view: WebView,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                showNotFound()
            }

            // API >= 23
            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (request.isForMainFrame) showNotFound()
            }

            // HTTP status error (misal 404/500)
            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                errorResponse: WebResourceResponse
            ) {
                if (request.isForMainFrame) {
                    val status = errorResponse.statusCode
                    if (status >= 400) showNotFound()
                }
            }

            // Optional: verifikasi SSL error → treat as not found
            override fun onReceivedSslError(
                view: WebView,
                handler: SslErrorHandler,
                error: SslError
            ) {
                handler.cancel()
                showNotFound()
            }
        }

        binding.webView.loadUrl(url.toString())
    }
    private fun showNotFound() {
        binding.webView.visibility = View.GONE
        binding.lnNotFound.visibility = View.VISIBLE
    }
}