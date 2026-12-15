package com.example.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class NetworkConnectivityObserver(context: Context) {
  private val connectivityManager =
    context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

  fun isCurrentlyOnline(): Boolean {
    val activeNetwork = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  fun observeIsOnline(): Flow<Boolean> =
    callbackFlow {
        trySend(isCurrentlyOnline())

        val callback =
          object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
              trySend(isCurrentlyOnline())
            }

            override fun onLost(network: Network) {
              val currentActive = connectivityManager.activeNetwork
              if (currentActive == null || currentActive == network) {
                trySend(false)
              } else {
                trySend(isCurrentlyOnline())
              }
            }

            override fun onCapabilitiesChanged(
              network: Network,
              networkCapabilities: NetworkCapabilities,
            ) {
              trySend(
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
                  isCurrentlyOnline()
              )
            }

            override fun onUnavailable() {
              trySend(false)
            }
          }

        try {
          connectivityManager.registerDefaultNetworkCallback(callback)
        } catch (_: Exception) {
          trySend(isCurrentlyOnline())
        }

        awaitClose {
          try {
            connectivityManager.unregisterNetworkCallback(callback)
          } catch (_: Exception) {
            // Already unregistered
          }
        }
      }
      .distinctUntilChanged()
}
