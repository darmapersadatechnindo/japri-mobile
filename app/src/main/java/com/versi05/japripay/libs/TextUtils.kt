package com.versi05.japripay.libs

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.Base64
import android.widget.ImageView
import android.widget.TextView
import com.versi05.japripay.R
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.text.replace

object TextUtils {
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    private const val KEY_SIZE = 32
    fun TextView.setRequiredLabel(label: String) {
        val fullText = "$label *"
        val spannable = SpannableString(fullText)
        spannable.setSpan(
            ForegroundColorSpan(Color.RED),
            fullText.length - 1,
            fullText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        this.text = spannable
    }
    fun md5(input: String): String {
        val bytes = MessageDigest.getInstance("MD5").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    data class MyContact(val name: String, val phone: String)

    fun tglChat(isoDate: String): String {
        try {
            val cleaned = isoDate
                .replace(Regex("\\.(\\d{3})\\d*"), ".$1") // ubah micro ke milli
                .replace("T", " ")
                .replace("+00:00", "+0000") // biar bisa dibaca SimpleDateFormat

            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSSZ", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

            inputFormat.timeZone = TimeZone.getTimeZone("UTC")
            val date = inputFormat.parse(cleaned) ?: return "-"

            val now = Calendar.getInstance()
            val msgTime = Calendar.getInstance()
            msgTime.time = date

            return when {
                now.get(Calendar.YEAR) == msgTime.get(Calendar.YEAR) &&
                        now.get(Calendar.DAY_OF_YEAR) == msgTime.get(Calendar.DAY_OF_YEAR) -> {
                    timeFormat.format(date) // Hari ini
                }

                now.apply { add(Calendar.DAY_OF_YEAR, -1) }
                    .get(Calendar.YEAR) == msgTime.get(Calendar.YEAR) &&
                        now.get(Calendar.DAY_OF_YEAR) == msgTime.get(Calendar.DAY_OF_YEAR) -> {
                    "Kemarin"
                }

                else -> dateFormat.format(date)
            }

        } catch (e: Exception) {
            return "-"
        }
    }

    fun dateNow():String{
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        val formattedDate = sdf.format(Date())
        return formattedDate
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
    fun formatRupiah(amount: String): String {
        val amountDouble = amount.toDoubleOrNull()
        val format = NumberFormat.getNumberInstance(Locale("in", "ID"))
        return "Rp. "+format.format(amountDouble)
    }
    fun formatNumber(amount: String): String {
        val amountDouble = amount.toDoubleOrNull()
        val format = NumberFormat.getNumberInstance(Locale("in", "ID"))
        return format.format(amountDouble)
    }
    fun formatIso(isoString: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")

        val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        outputFormat.timeZone = TimeZone.getTimeZone("Asia/Jakarta")

        val date = inputFormat.parse(isoString)
        return outputFormat.format(date!!)
    }
    fun getOperator(newText: String,imageViews: ImageView? = null) : String {
        if (newText.length >= 4) {
            val prefix = newText.take(4).filter { it.isDigit() }
            if (prefix.length == 4) {
                val provider = when {
                    Regex("^(0811|0812|0813|0821|0822|0823|0851|0852|0853)").containsMatchIn(prefix) -> "TELKOMSEL"
                    Regex("^(0814|0815|0816|0855|0856|0857|0858)").containsMatchIn(prefix) -> "INDOSAT"
                    Regex("^(0817|0818|0819|0859|0877|0878)").containsMatchIn(prefix) -> "XL"
                    Regex("^(0895|0896|0897|0898|0899)").containsMatchIn(prefix) -> "TRI"
                    Regex("^(0881|0882|0883|0884|0885|0886|0887)").containsMatchIn(prefix) -> "SMARTFREN"
                    Regex("^(0831|0832|0833|0838)").containsMatchIn(prefix) -> "AXIS"
                    else -> ""
                }
                when(provider){
                    "TELKOMSEL"->{
                        imageViews?.setImageResource(R.drawable.telkomsel)
                    }
                    "INDOSAT"->{
                        imageViews?.setImageResource(R.drawable.indosat)
                    }
                    "XL"->{
                        imageViews?.setImageResource(R.drawable.xl)
                    }
                    "TRI"->{
                        imageViews?.setImageResource(R.drawable.three)
                    }
                    "SMARTFREN"->{
                        imageViews?.setImageResource(R.drawable.smartfren)
                    }
                    "AXIS"->{
                        imageViews?.setImageResource(R.drawable.axis)
                    }
                }
                return provider
            }
        }
        return ""
    }
    private fun getKey(key: String): SecretKeySpec {
        val paddedKey = key.padEnd(KEY_SIZE, '0').substring(0, KEY_SIZE)
        return SecretKeySpec(paddedKey.toByteArray(), "AES")
    }
    fun encrypt(plainText: String, secret: String): String {
        val cipher = Cipher.getInstance(ALGORITHM)
        val keySpec = getKey(secret)
        val iv = ByteArray(16)
        SecureRandom().nextBytes(iv)
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, IvParameterSpec(iv))
        val encrypted = cipher.doFinal(plainText.toByteArray())
        val result = iv + encrypted
        return Base64.encodeToString(result, Base64.DEFAULT)
    }

    fun decrypt(encryptedBase64: String, secret: String): String {
        val data = Base64.decode(encryptedBase64, Base64.DEFAULT)
        val iv = data.copyOfRange(0, 16)
        val encrypted = data.copyOfRange(16, data.size)
        val cipher = Cipher.getInstance(ALGORITHM)
        val keySpec = getKey(secret)
        cipher.init(Cipher.DECRYPT_MODE, keySpec, IvParameterSpec(iv))
        val decrypted = cipher.doFinal(encrypted)
        return String(decrypted)
    }
    fun getTimeAgo(isoDate: String): String {
        // 1. Parse ISO string pake SimpleDateFormat (UTC)
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale("id"))
            .apply { timeZone = TimeZone.getTimeZone("UTC") }

        val past: Date = try {
            sdf.parse(isoDate)!!
        } catch (e: Exception) {
            return "" // kalo gagal parse, kosong aja
        }

        // 2. Hitung selisih dalam millisecond
        val now = System.currentTimeMillis()
        val diff = now - past.time

        // 3. Konversi ke unit yang diinginkan
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours   = minutes / 60
        val days    = hours / 24
        val months  = days / 30
        val years   = days / 365

        // 4. Return string ala bahasa Indonesia
        return when {
            years > 0   -> "${years} tahun"
            months > 0  -> "${months} bulan"
            days > 0    -> if (days == 1L) "Kemarin" else "${days} hari"
            hours > 0   -> "${hours} jam"
            minutes > 0 -> "${minutes} menit"
            seconds <= 5-> "Baru saja"
            else        -> "${seconds} detik"
        }
    }
    fun city(kab: String): String{
        return kab.replace("KABUPATEN ", "", ignoreCase = true)
            .replace("KOTA ", "", ignoreCase = true)
            .lowercase()
            .split(" ")
            .joinToString(" ") { it.replaceFirstChar { ch -> ch.uppercase() } }
            .trim()
    }
}