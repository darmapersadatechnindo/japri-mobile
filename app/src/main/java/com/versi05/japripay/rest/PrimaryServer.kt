package com.versi05.japripay.rest

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.libs.SessionManager.getCode
import com.versi05.japripay.rest.RestApi.getRequest
import com.versi05.japripay.rest.RestApi.postRequest

import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

object PrimaryServer {

    suspend fun Context.showSliderOpening(): JSONObject {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}sliderOpening") { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.sliderHome(): JSONObject {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}sliderHome") { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.sliderSayuran(): JSONObject {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}sayuran") { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.getProduct(pages: String): JSONObject {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}allProduct?page=${pages}") { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.getMember(): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            postRequest("${BuildConfig.BASE_URL}getMember",payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONObject("data"))
            }
        }
    }
    suspend fun Context.getUpline(code: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", code)
            postRequest("${BuildConfig.BASE_URL}getMember",payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONObject("data"))
            }
        }
    }
    suspend fun Context.authUser(phone:String, password: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("phone", phone)
            payload.put("password", password)
            postRequest("${BuildConfig.BASE_URL}auth",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.getNews(category: String): JSONArray {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("category", category)
            postRequest("${BuildConfig.BASE_URL}getNews", payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.getCategory(): JSONArray {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}getCategory") { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.listWallet(): JSONArray {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}listEmoney") { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.listPrabayar(category: String,operator: String): JSONArray {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("category", category)
            payload.put("operator", operator)
            postRequest("${BuildConfig.BASE_URL}listPrabayar", payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.getBank(): JSONArray {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}getBank") { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.updateToken(token: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("token", token)
            postRequest("${BuildConfig.BASE_URL}updateToken", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.getConfig(): JSONObject {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}config") { jsonResponse ->
                continuation.resume(jsonResponse.getJSONObject("data"))
            }
        }
    }
    @SuppressLint("HardwareIds")
    suspend fun Context.cekDevice(): JSONObject {
        return suspendCoroutine { continuation ->
            val device = Settings.Secure.getString(
                contentResolver,
                Settings.Secure.ANDROID_ID
            )
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("device", device)
            postRequest("${BuildConfig.BASE_URL}cekDevice", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.cekMembers(phone: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("phone", phone)
            postRequest("${BuildConfig.BASE_URL}cekMembers", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    @SuppressLint("HardwareIds")
    suspend fun Context.registerUser(name: String, phone: String, password: String,
                                     upline: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            val device = Settings.Secure.getString(
                contentResolver,
                Settings.Secure.ANDROID_ID
            )
            payload.put("name", name)
            payload.put("phone", phone)
            payload.put("password", password)
            payload.put("upline", upline)
            payload.put("device", device)
            postRequest("${BuildConfig.BASE_URL}register",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.getPascabayar(brand: String): JSONArray {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("brand", brand)
            postRequest("${BuildConfig.BASE_URL}getPascabayar", payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.listBonus(): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            postRequest("${BuildConfig.BASE_URL}listBonus", payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONObject("data"))
            }
        }
    }
    suspend fun Context.listVoucher(): JSONArray {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}listVoucher") { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.searchProduct(pages: String,search:String): JSONObject {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}searchProduct?page=${pages}&search=${search}") { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.productDetail(productId: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("productId", productId)
            postRequest("${BuildConfig.BASE_URL}detailProduct", payload) { jsonResponse ->
                continuation.resume(jsonResponse.getJSONObject("data"))
            }
        }
    }
    suspend fun Context.getUser(code: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", code)
            postRequest("${BuildConfig.BASE_URL}getUser", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.listCart(): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            postRequest("${BuildConfig.BASE_URL}listCart", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }



    suspend fun Context.updateCart(invoice: String, condition: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("invoice", invoice)
            payload.put("condition", condition)
            postRequest("${BuildConfig.BASE_URL}updateCart", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.addCart(product: String,variant: String, qty: String,type: String,category: String,upgrade: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("product", product)
            payload.put("variant", variant)
            payload.put("qty", qty)
            payload.put("type", type)
            payload.put("category", category)
            payload.put("upgrade", upgrade)
            postRequest("${BuildConfig.BASE_URL}addCart", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.countCart(): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            postRequest("${BuildConfig.BASE_URL}countCart", payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.getUpgrade(pages: String): JSONObject {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}allUpgrade?page=${pages}") { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.updateImage(image: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("image", image)
            postRequest("${BuildConfig.BASE_URL}updateImage",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }

    suspend fun Context.updateName(name: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("name", name)
            postRequest("${BuildConfig.BASE_URL}updateName",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.updatePassword(password: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", getCode())
            payload.put("password", password)
            postRequest("${BuildConfig.BASE_URL}updatePassword",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }

    suspend fun Context.insertAddress(
        members: String, name:String, alamat:String, provinsi:String, kabupaten:String,
        kecamatan:String, kelurahan:String, kodePos:String, latitude:String, longitude:String)
            : JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("members", members)
            payload.put("name", name)
            payload.put("alamat", alamat)
            payload.put("provinsi", provinsi)
            payload.put("kabupaten", kabupaten)
            payload.put("kecamatan", kecamatan)
            payload.put("kelurahan", kelurahan)
            payload.put("kodePos", kodePos)
            payload.put("latitude", latitude)
            payload.put("longitude", longitude)
            postRequest("${BuildConfig.BASE_URL}insertAddress",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.updateAddress(
        id:Int, members: String, name:String, alamat:String, provinsi:String, kabupaten:String,
        kecamatan:String, kelurahan:String, kodePos:String, latitude:String, longitude:String)
            : JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("id", id)
            payload.put("members", members)
            payload.put("name", name)
            payload.put("alamat", alamat)
            payload.put("provinsi", provinsi)
            payload.put("kabupaten", kabupaten)
            payload.put("kecamatan", kecamatan)
            payload.put("kelurahan", kelurahan)
            payload.put("kodePos", kodePos)
            payload.put("latitude", latitude)
            payload.put("longitude", longitude)
            postRequest("${BuildConfig.BASE_URL}updateAddress",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.infoStore(code: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", code)
            postRequest("${BuildConfig.BASE_URL}infoStore",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.productStore(pages: String,code: String): JSONObject {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}allProductStrore?page=${pages}&code=${code}") { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.review(code: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("code", code)
            postRequest("${BuildConfig.BASE_URL}review",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.sendOtp(phone: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("phone", phone)
            postRequest("${BuildConfig.BASE_URL}sendOtp",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.validationOtp(phone: String,code:String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("phone", phone)
            payload.put("code", code)
            postRequest("${BuildConfig.BASE_URL}validationOtp",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.productCategory(): JSONArray {
        return suspendCoroutine { continuation ->
            getRequest("${BuildConfig.BASE_URL}productCategory") { jsonResponse ->
                continuation.resume(jsonResponse.getJSONArray("data"))
            }
        }
    }
    suspend fun Context.addProduct(name: String,brand: String,category: String,
                                   desc: String,discount: String,cashBack: String,
                                   image: String,variant: String): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("name", name)
            payload.put("brand", brand)
            payload.put("category", category)
            payload.put("desc", desc)
            payload.put("discount", discount)
            payload.put("cashBack", cashBack)
            payload.put("image", image)
            payload.put("variant", variant)
            payload.put("members", getCode())
            postRequest("${BuildConfig.BASE_URL}addProduct",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
    suspend fun Context.deleteAddress(id: Int): JSONObject {
        return suspendCoroutine { continuation ->
            val payload = JSONObject()
            payload.put("id", id)
            postRequest("${BuildConfig.BASE_URL}deleteAddress",payload) { jsonResponse ->
                continuation.resume(jsonResponse)
            }
        }
    }
}