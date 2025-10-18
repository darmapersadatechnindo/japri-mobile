package com.versi05.japripay.service

import android.content.Context
import android.util.Log
import com.versi05.japripay.libs.SessionManager.getCode
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.filter.FilterOperation
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.json.JSONArray
import org.json.JSONObject

object SupabaseUtils {
    val supabaseUrl = "https://wcnbhdsqqciskeaulzmz.supabase.co"
    val supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6IndjbmJoZHNxcWNpc2tlYXVsem16Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTMyMTA0ODgsImV4cCI6MjA2ODc4NjQ4OH0.G01Raahg3RAx2jiBMqjsCNn9w6ok4aNnKEfgG3CXyy8"

    val supabase by lazy {
        createSupabaseClient(supabaseUrl, supabaseKey) {
            defaultSerializer = KotlinXSerializer(
                Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                }
            )
            install(Postgrest)
            install(Realtime)
        }
    }

    @Serializable
    data class UserRow(
        val id: Long? = null,
        val code: String,
        val name: String,
        val image: String? = null,
        val fcm: String? = null,
        val phone: String? = null,
        val status: Boolean? = null
    )
    @Serializable
    data class RoomRow(
        val id: Long? = null,
        val user_1: String,
        val user_2: String,
        val created_at: String? = null
    )
    @Serializable
    data class MessageRow(
        val id: Long? = null,
        val room_id: Int,
        val sender_code: String,
        val receiver_code: String,
        val content: String,
        val ack: Int = 0,
        val created_at: String? = null
    )
    @Serializable
    data class ProvinceRow(
        val id: Int,
        val name: String
    )
    @Serializable
    data class RegencyRow(
        val id: Int,
        val prov_id:String,
        val name: String
    )
    @Serializable
    data class DistrictsRow(
        val id: Int,
        val kab_id:String,
        val name: String
    )
    @Serializable
    data class VillageRow(
        val id: Long,
        val kec_id: String,
        val name: String
    )
    @Serializable
    data class PostalCodeRow(
        val id: Int,
        val village:String,
        val district: String,
        val regency: String,
        val province: String,
        val code: String
    )
    @Serializable
    data class SenderRow(
        val id: Long,
        val origin:String,
        val destination: String,
    )
    @Serializable
    data class CourierRateInsert(
        val id_ongkir: Long,
        val code_courier: String,
        val layanan: String,
        val duration: String? = null,
        val description: String? = null,
        val cod: Boolean = false,
        val collection: String? = null,
        val tarif: Int
    )
    @Serializable
    data class CouriersRow(
        val code: String,
        val name: String,
        val logo: String,
    )
    @Serializable
    data class CourierRateWithLogo(
        val id_ongkir: Long,
        val code_courier: String,
        val layanan: String,
        val duration: String? = null,
        val description: String? = null,
        val cod: Boolean? = false,
        val collection: String? = null,
        val tarif: Int,
        val logo: String? = null
    )
    suspend fun selectCouriers(name: String): JSONObject {
        val result = supabase.from("courier").select {
            filter {
                CouriersRow::name eq name
            }
        }.decodeSingleOrNull<CouriersRow>()

        val json = JSONObject()
        if (result != null) {
            json.put("code", result.code)
            json.put("logo", result.logo)
        } else {
            json.put("error", "Kurir tidak ditemukan")
        }
        return json
    }

    suspend fun getCourierRatesWithLogo(
        origin: String,
        destination: String
    ): JSONArray {
        val list = supabase.postgrest
            .rpc("get_courier_rates_with_logo", mapOf(
                "origin_input" to origin,
                "destination_input" to destination
            ))
            .decodeList<CourierRateWithLogo>() // Ini benar

        val jsonString = Json.encodeToString(list)
        return JSONArray(jsonString)
    }

    suspend fun saveOngkirAndCourierRates(
        origin: String,
        destination: String,
        courierRatesJsonArray: JSONArray,
        onSuccess: () -> Unit
    ) {
        try {
            val ongkirInsert = supabase.from("ongkir").insert(
                mapOf(
                    "origin" to origin,
                    "destination" to destination
                )
            ) { select() }.decodeSingle<SenderRow>()

            val ongkirId = ongkirInsert.id
            val courierRates = mutableListOf<CourierRateInsert>()
            for (i in 0 until courierRatesJsonArray.length()) {
                val courier = courierRatesJsonArray.getJSONObject(i)
                val collectionArray = courier.optJSONArray("available_collection_method")
                val collection = collectionArray?.join(",")?.replace("\"", "") ?: ""
                val rate = CourierRateInsert(
                    id_ongkir = ongkirId,
                    code_courier = courier.getString("company"),
                    layanan = "${courier.getString("courier_name")} ${courier.getString("courier_service_name")}",
                    duration = courier.optString("duration", null),
                    description = courier.optString("description", null),
                    cod = courier.optBoolean("available_for_cash_on_delivery", false),
                    collection = collection,
                    tarif = courier.getInt("price")
                )

                courierRates.add(rate)
            }
            supabase.from("courier_rate").insert(courierRates)
            onSuccess()
        } catch (e: Exception) {
            Log.e("cekIsert", "Gagal insert: ${e.message}", e)
        }
    }

    suspend fun showDataSender(origin: String,destination: String): Any {
        val result = supabase.from("ongkir").select{
            filter {
                SenderRow::origin eq origin
                SenderRow::destination eq destination
            }
            count(Count.EXACT)
        }.countOrNull()
        return result ?: 0
    }
    suspend fun showDataProvince(): JSONArray{
        val result = supabase.from("provinsi").select().decodeList<ProvinceRow>()
        val jsonArray = JSONArray()
        result.forEach { row ->
            val jsonObject = JSONObject()
            jsonObject.put("id", row.id)
            jsonObject.put("name", row.name)
            jsonArray.put(jsonObject)
        }
        return jsonArray
    }
    suspend fun showDataRegency(provId: String): JSONArray{
        val result = supabase.from("kabupaten").select{
            filter {
                RegencyRow::prov_id eq provId
            }
        }.decodeList<RegencyRow>()
        val jsonArray = JSONArray()
        result.forEach { row ->
            val jsonObject = JSONObject()
            jsonObject.put("id", row.id)
            jsonObject.put("name", row.name)
            jsonArray.put(jsonObject)
        }
        return jsonArray
    }
    suspend fun showDataDistricts(kabId: String): JSONArray{
        val result = supabase.from("kecamatan").select{
            filter {
                DistrictsRow::kab_id eq kabId
            }
        }.decodeList<DistrictsRow>()
        val jsonArray = JSONArray()
        result.forEach { row ->
            val jsonObject = JSONObject()
            jsonObject.put("id", row.id)
            jsonObject.put("name", row.name)
            jsonArray.put(jsonObject)
        }
        return jsonArray
    }
    suspend fun showDataVillages(kecId: String): JSONArray {
        val result = supabase.from("villages")
            .select {
                filter {
                    eq("kec_id", kecId)
                }
            }
            .decodeList<VillageRow>()
        val jsonArray = JSONArray()
        result.forEach { row ->
            val jsonObject = JSONObject()
            jsonObject.put("id", row.id)
            jsonObject.put("name", row.name)
            jsonArray.put(jsonObject)
        }
        return jsonArray
    }
    fun String.capitalizeWords(): String =
        split(" ").joinToString(" ") { it.lowercase().replaceFirstChar { ch -> ch.uppercaseChar() } }
    fun String.cleanRegency(): String {
        return this.replace(Regex("^KABUPATEN\\s+", RegexOption.IGNORE_CASE), "")
            .replace(Regex("^KOTA\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
            .lowercase()
            .replaceFirstChar { it.uppercaseChar() }
    }

    suspend fun showDataPostalCode(
        province: String,
        regency: String,
        district: String,
        village: String
    ): String{
        val result = supabase.from("kodepos").select{
            filter {
                PostalCodeRow::province eq province.capitalizeWords()
                PostalCodeRow::regency eq regency.cleanRegency()
                PostalCodeRow::district eq district.capitalizeWords()
                PostalCodeRow::village eq village.capitalizeWords()
            }
        }.decodeList<PostalCodeRow>()

        return result.firstOrNull()?.code ?: "NOT_FOUND"
    }
    suspend fun showMessage(roomId: Int): JSONArray{
        val result = supabase.from("messages").select {
            filter {
                MessageRow::room_id eq roomId
            }
            order("id", Order.ASCENDING)
        }.decodeList<MessageRow>()
        val jsonArray = JSONArray()

        result.forEach { msg ->
            val jsonObj = JSONObject().apply {
                put("id", msg.id)
                put("room_id", msg.room_id)
                put("sender_code", msg.sender_code)
                put("receiver_code", msg.receiver_code)
                put("content", msg.content)
                put("ack", msg.ack)
                put("created_at", msg.created_at)
            }
            jsonArray.put(jsonObj)
        }
        return jsonArray
    }
    suspend fun insertMessage(
        roomId: Int,
        sender: String,
        receiver: String,
        text: String,
        ack: Int
    ): MessageRow {
        val row = MessageRow(
            room_id = roomId,
            sender_code = sender,
            receiver_code = receiver,
            content = text,
            ack = 1
        )

        return supabase
            .from("messages")
            .insert(row) { select() }
            .decodeSingle<MessageRow>()
    }
    suspend fun createRoom(sender: String, receiver: String): Long {
        val (u1, u2) = if (sender <= receiver) sender to receiver else receiver to sender
        val table = supabase.from("room")
        val existing = table.select {
            filter {
                and {
                    RoomRow::user_1 eq u1
                    RoomRow::user_2 eq u2
                    RoomRow::user_1 eq u2
                    RoomRow::user_2 eq u1
                }
            }
            limit(1)
        }.decodeList<RoomRow>()
            .firstOrNull()

        if (existing != null) return existing.id!!
        return try {
            table.insert(RoomRow(user_1 = u1, user_2 = u2)) {
                select()
            }.decodeSingle<RoomRow>().id!!
        } catch (e: PostgrestRestException) {
            if (e.code?.toInt() == 23505) {
                table.select {
                    filter {
                        and {
                            RoomRow::user_1 eq u1
                            RoomRow::user_2 eq u2
                        }
                    }
                    limit(1)
                }.decodeSingle<RoomRow>().id!!
            } else throw e
        }
    }
    suspend fun upsertUser(
        code: String,
        phone: String,
        name: String,
        image: String? = null,
        fcm: String? = null
    ): UserRow {
        val row = UserRow(code = code, phone = phone, name = name, image = image, fcm = fcm)
        val table = supabase.from("users")
        return try {
            table.insert(listOf(row)) {
                select()
            }.decodeSingle()
        } catch (e: PostgrestRestException) {
            if (e.code?.toInt() == 23505) {
                table.update(row) {
                    filter { eq("code", code) }
                    select()
                }.decodeSingle()
            } else {
                throw e
            }
        }
    }

    suspend fun updateFcm(token:String, code: String){
        supabase.from("users").update(
            {
                UserRow::fcm setTo token
            }
        ){
            filter {
                UserRow::code eq code
            }
        }
    }
    suspend fun updateImages(image:String, code: String){
        supabase.from("users").update(
            {
                UserRow::image setTo image
            }
        ){
            filter {
                UserRow::code eq code
            }
        }
    }
    suspend fun updateStatus(status: Boolean, code: String){
        supabase.from("users").update(
            {
                UserRow::status setTo status
            }
        ){
            filter {
                UserRow::code eq code
            }
        }
    }
    suspend fun sendSeen(context: Context){
        val code = context.getCode()
        supabase.from("messages").update(
            {
                MessageRow::ack setTo 2
            }
        ){
            filter {
                MessageRow::receiver_code eq code
            }
        }
    }
    suspend fun listChat(context: Context): JSONArray {
        val loginCode = context.getCode()
        val jsonArray = JSONArray()

        val rooms = supabase.from("room")
            .select {
                filter {
                    or {
                        RoomRow::user_1 eq loginCode
                        RoomRow::user_2 eq loginCode
                    }
                }
            }
            .decodeList<RoomRow>()

        val resultList = mutableListOf<JSONObject>()

        for (room in rooms) {
            val lawanCode = if (room.user_1 == loginCode) room.user_2 else room.user_1

            val user = supabase.from("users")
                .select {
                    filter { UserRow::code eq lawanCode }
                    limit(1)
                }
                .decodeSingleOrNull<UserRow>()

            val lastMessage = supabase.from("messages")
                .select {
                    filter { MessageRow::room_id eq (room.id?.toInt() ?: -1) }
                    order("created_at", Order.DESCENDING)
                    limit(1)
                }
                .decodeSingleOrNull<MessageRow>()

            if (lastMessage?.content.isNullOrEmpty()) continue

            val unreadCount = supabase.from("messages")
                .select {
                    filter {
                        MessageRow::room_id eq (room.id?.toInt() ?: -1)
                        MessageRow::ack eq 1
                        MessageRow::receiver_code eq loginCode
                    }
                }
                .decodeList<MessageRow>()
                .size

            val item = JSONObject().apply {
                put("roomId", room.id)
                put("name", user?.name ?: "")
                put("code", user?.code ?: "")
                put("image", user?.image ?: "")
                put("lastMessage", lastMessage.content)
                put("fromMe", lastMessage.sender_code == loginCode)
                put("ack", lastMessage.ack == 2)
                put("time", lastMessage.created_at)
                put("unreadCount", unreadCount)
            }
            resultList.add(item)
        }
        // Urutkan berdasarkan pesan terbaru
        resultList.sortByDescending { it.getString("time") }
        resultList.forEach { jsonArray.put(it) }
        return jsonArray
    }

}

