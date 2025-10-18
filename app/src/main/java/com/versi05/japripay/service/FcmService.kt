package com.versi05.japripay.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.versi05.japripay.R
import kotlin.toString
import androidx.core.net.toUri
import com.bumptech.glide.Glide
import com.versi05.japripay.BuildConfig
import com.versi05.japripay.chat.ChatActivity
import com.versi05.japripay.chat.ViewChatActivity
import com.versi05.japripay.home.HomeActivity
import com.versi05.japripay.invoice.InvoicePpobFragment
import com.versi05.japripay.invoice.InvoiceTopUpFragment
import com.versi05.japripay.invoice.InvoiceActivity
import org.json.JSONObject
import kotlin.apply
import kotlin.jvm.java

class FcmService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val data = remoteMessage.data
        val title = remoteMessage.notification?.title.toString()
        val body = remoteMessage.notification?.body.toString()
        val type = data["type"].toString()
        val invoice = data["invoice"].toString()
        val link = data["link"].toString()
        val category = invoice.split("-")
        val app = applicationContext as JapriApplication
        if (app.isInForeground()) {
            val activityName = app.getCurrentActivityName()
            if(type == "japripay" || type == "order"){
                if(activityName != "InvoiceActivity"){
                    val intent = Intent(this, InvoiceActivity::class.java)
                    intent.putExtra("invoice", invoice)
                    intent.putExtra("type", "done")
                    if(category[0] == "pra"){
                        intent.putExtra("category", "ppob")
                    }else if(category[0] == "order"){
                        intent.putExtra("category", "order")

                    }else{
                        intent.putExtra("category", "topup")
                    }
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    return
                }else{
                    val activity = app.currentActivity as InvoiceActivity
                    if(category[0] == "pra"){
                        activity.loadFragment(InvoicePpobFragment(),invoice)
                        return
                    }
                    if(category[0] == "topup"){
                        activity.loadFragment(InvoiceTopUpFragment(),invoice)
                        return
                    }
                }
            }else{
                if(activityName != "ChatActivity" && activityName != "ViewChatActivity"){
                    val json = JSONObject(data["data"].toString())
                    if (json.has("sender") && json.has("chat")) {
                        val sender = json.getJSONObject("sender")
                        val chat = json.getJSONObject("chat")
                        showMessage(title, body, sender, chat)
                    }


                }
                if(activityName == "ChatActivity"){
                    val activity = app.currentActivity as ChatActivity
                    activity.loadChat()
                    return
                }
                if(activityName == "ViewChatActivity"){
                    val activity = app.currentActivity as ViewChatActivity
                    val json = JSONObject(data["data"].toString())
                    if(data["category"].toString() == "seend"){
                        Log.d("cekStatus", "${data["data"]}")
                        val statusRaw = data["data"]
                        if (statusRaw != null && statusRaw != JSONObject.NULL) {
                            val status = JSONObject(statusRaw)
                            activity.updateStatus(
                                status.getString("code"),
                                status.getBoolean("status")
                            )
                        } else {
                            Log.w("cekStatus", "Status is null or not valid JSON")
                        }

                    }
                    if(data["category"].toString() == "new_chat"){
                        activity.loadData(json.getJSONObject("chat").getString("room_id"))
                        return
                    }
                }
            }
        } else {
            if(type == "japripay"){
                showNotification(title, body, type, invoice,link)
            }
        }
    }
    private fun showMessage(title: String, body: String, sender: JSONObject,chat: JSONObject) {
        val channelId   = "japri_chat"
        val channelName = "Japri Chat"
        val notifManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Channel untuk chat Japri"
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(true)
                setShowBadge(true)
            }
            notifManager.createNotificationChannel(channel)
        }
        val imageUrl = sender.getString("image")
        val validImage = imageUrl != "null" && imageUrl.isNotEmpty()
        val bmp = if (validImage) {
            Glide.with(applicationContext)
                .asBitmap()
                .load(imageUrl)
                .circleCrop()
                .submit()
                .get()
        } else {
            Glide.with(applicationContext)
                .asBitmap()
                .load("${BuildConfig.HOST_URL}images/users.png")
                .circleCrop()
                .submit()
                .get()
        }
        val remoteView = RemoteViews(packageName, R.layout.notification_custom).apply {
            setTextViewText(R.id.tvTitle, title)
            setTextViewText(R.id.tvBody, body)
            setImageViewBitmap(R.id.imgProfile, bmp)
        }
        val reqCode  = (title + body).hashCode()
        val intent = Intent(this, ViewChatActivity::class.java).apply {
            putExtra("roomId", chat.getString("room_id"))
            putExtra("name", sender.getString("name"))
            putExtra("image", sender.getString("image"))
            putExtra("code", sender.getString("code"))
        }
        val backIntent = Intent(this, HomeActivity::class.java)
        val stackBuilder = TaskStackBuilder.create(this).apply {
            addNextIntent(backIntent)  // ini activity sebelum ViewChat
            addNextIntent(intent)
        }
        val pendingIntent = stackBuilder.getPendingIntent(
            reqCode, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.icon)
            .setCustomContentView(remoteView)
            .setCustomBigContentView(remoteView)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notifManager.notify(title.hashCode(), notif)
    }

    fun showNotification(title: String, body: String, type: String, invoice: String,link: String) {
        val context = applicationContext

        val channelId = "japri_channel"
        val channelName = "Japri Notifications"

        // 1. Buat Notification Channel (untuk Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Channel untuk notifikasi Japri"
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(true)
                setShowBadge(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
        val deepLinkUri = link.toUri()

        val intent = Intent(context, InvoiceActivity::class.java).apply {
            data = deepLinkUri
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            (invoice + type).hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.icon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setContentIntent(pendingIntent)
        val notificationManager = NotificationManagerCompat.from(context)
        val notificationId = (invoice + type).hashCode()
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        notificationManager.notify(notificationId, notificationBuilder.build())
    }
}