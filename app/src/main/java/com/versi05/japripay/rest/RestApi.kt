package com.versi05.japripay.rest

import android.content.Context
import android.util.Log
import com.android.volley.DefaultRetryPolicy
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.versi05.japripay.BuildConfig
import org.json.JSONObject

object RestApi {
    fun Context.postRequest(url: String, jsonPayload: JSONObject? = null,
                            onSuccess: (JSONObject) -> Unit
    ) {
        val requestQueue = Volley.newRequestQueue(this)
        val request = object : JsonObjectRequest(Method.POST, url,jsonPayload,
            { response -> onSuccess(response) },
            {
                error ->
                if (error.networkResponse != null) {
                    Log.e("VolleyError", "Error code: " + error.networkResponse.statusCode);
                    Log.e("VolleyError", "Response: " + error.networkResponse.data+" "+url);
                }
            }
        ) {
            override fun getHeaders(): Map<String, String> {
                return mapOf(
                    "Content-Type" to "application/json",
                    "Origin" to BuildConfig.ORIGIN,
                    "x-api-key" to BuildConfig.API_KEY,
                    "User-Agent" to BuildConfig.USER_AGENT
                )
            }
        }
        request.retryPolicy = DefaultRetryPolicy(
            15000,
            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )
        requestQueue.add(request)
    }

    fun Context.getRequest(url: String, onSuccess: (JSONObject) -> Unit ) {
        val requestQueue = Volley.newRequestQueue(this)
        val request = object : StringRequest(Method.GET, url,
            { response -> onSuccess(JSONObject(response)) },
            { error ->
                Log.e("VolleyError", "Response: " + error +" "+url);
            }
        ) {
            override fun getHeaders(): Map<String, String> {
                return mapOf(
                    "Origin" to BuildConfig.ORIGIN,
                    "x-api-key" to BuildConfig.API_KEY,
                    "User-Agent" to BuildConfig.USER_AGENT
                )
            }
        }
        request.retryPolicy = DefaultRetryPolicy(
            15000,
            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )
        requestQueue.add(request)
    }

}