package com.versi05.japripay.base

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object NetworkStatusManager {

    private val _status = MutableStateFlow(NetworkStatus.Available)
    val status: StateFlow<NetworkStatus> = _status.asStateFlow()

    private var registered = false
    private lateinit var connectivityManager: ConnectivityManager

    // Optional: kasih sedikit delay untuk pastikan stabil
    private var stabilizeJob: Job? = null
    private const val STABILIZE_MS = 600L

    fun init(context: Context) {
        if (registered) return
        connectivityManager =
            context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)
        registered = true
        // Set initial status
        refreshInitial()
    }

    private fun refreshInitial() {
        val network = connectivityManager.activeNetwork
        val caps = connectivityManager.getNetworkCapabilities(network)
        val ok = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        _status.value = if (ok) NetworkStatus.Available else NetworkStatus.Lost
    }

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            stabilize(NetworkStatus.Available)
        }

        override fun onLost(network: Network) {
            stabilize(NetworkStatus.Lost)
        }

        override fun onUnavailable() {
            stabilize(NetworkStatus.Lost)
        }
    }

    private fun stabilize(target: NetworkStatus) {
        stabilizeJob?.cancel()
        stabilizeJob = CoroutineScope(Dispatchers.Default).launch {
            delay(STABILIZE_MS)
            _status.emit(target)
        }
    }
}

enum class NetworkStatus {
    Available, Lost
}