package com.versi05.japripay.rest

import android.content.Context
import android.util.Log
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.libs.SessionManager.getBaseUrl
import com.versi05.japripay.libs.SessionManager.getCode
import com.versi05.japripay.rest.RestApi.getRequest
import com.versi05.japripay.rest.RestApi.postRequest
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

object TransactionServer {
    suspend fun Context.lastTrxPrabayar(category: String): JSONArray {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("category", category)
            postRequest("${getBaseUrl()}getLastTrxPrabayar", payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.trxPrabayar(productCode:String, customer:String,produk:String,
                                    price:String,category:String,bankCode:String,
                                    uniq:String,admin:String,total:String,bankName:String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("productcode", productCode)
            payload.put("customer", customer)
            payload.put("produk", produk)
            payload.put("price", price)
            payload.put("uniq", uniq)
            payload.put("admin", admin)
            payload.put("total", total)
            payload.put("code", getCode())
            payload.put("category", category)
            payload.put("bank_code", bankCode)
            payload.put("bank_name", bankName)
            Log.d("trxPrabayar",payload.toString())
            postRequest("${getBaseUrl()}trxPrabayar", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }

    suspend fun Context.getTopUp(invoice:String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("invoice", invoice)
            postRequest("${getBaseUrl()}getTopUp",payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONObject("data"))
            }
        }
    }
    suspend fun Context.getTrxPrabayar(invoice: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("invoice", invoice)
            postRequest("${getBaseUrl()}getTrxPrabayar", payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONObject("data"))
            }
        }
    }
    suspend fun Context.topUp(otomatis: Int,code:String,bank:String,amount:String,norek: String,namaRek: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("otomatis", otomatis)
            payload.put("bankCode", code)
            payload.put("bank", bank)
            payload.put("amount", amount)
            payload.put("norek", norek)
            payload.put("namaRek", namaRek)
            postRequest("${getBaseUrl()}topUp",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.transferBalance(receiver:String, amount:String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("receiver", receiver)
            payload.put("amount", amount)
            postRequest("${getBaseUrl()}transferSaldo", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.cekPasca(product: String,customer: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("product", product)
            payload.put("customer", customer)
            postRequest("${getBaseUrl()}cekPasca", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.sendCheckOut(payloads: JSONArray): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("payload", payloads)
            payload.put("code", getCode())
            postRequest("${getBaseUrl()}checkOut", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.getTransaction(): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            postRequest("${getBaseUrl()}getTransaction", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.setFinish(resi: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("resi", resi)
            postRequest("${getBaseUrl()}setFinish", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.cekTrx(): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("members", getCode())
            postRequest("${getBaseUrl()}cekTrx", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
}