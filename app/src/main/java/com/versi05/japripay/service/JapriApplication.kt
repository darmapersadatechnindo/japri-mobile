package com.versi05.japripay.service

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import com.versi05.japripay.base.NetworkStatusManager

class JapriApplication: Application(),  Application.ActivityLifecycleCallbacks {
    var isAppInForeground = false
    var currentActivity: Activity? = null

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
    }
    fun isInForeground(): Boolean {
        return isAppInForeground
    }

    fun getCurrentActivityName(): String {
        return currentActivity?.javaClass?.simpleName ?: "Unknown"
    }

    override fun onActivityResumed(activity: Activity) {
        isAppInForeground = true
        currentActivity = activity
    }

    override fun onActivityPaused(activity: Activity) {
        isAppInForeground = false
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}