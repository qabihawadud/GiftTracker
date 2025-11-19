package com.gifttracker.apps.znwuk.service

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import com.appsflyer.AppsFlyerLib
import com.gifttracker.apps.znwuk.data.preferences.PreferencesManager
import com.gifttracker.apps.znwuk.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ServerService(private val context: Context) {
    private val preferencesManager = PreferencesManager(context)
    private val apiService = NetworkModule.apiService
    
    suspend fun fetchServerData(): ServerResponse? {
        return withContext(Dispatchers.IO) {
            try {
                val appsFlyerId = AppsFlyerLib.getInstance().getAppsFlyerUID(context) ?: ""
                if (appsFlyerId.isNotEmpty()) {
                    val eventValues = mapOf("apps_id" to appsFlyerId)
                    AppsFlyerLib.getInstance().logEvent(context, "apps_id_event", eventValues)
                }
                
                val os = "Android ${Build.VERSION.RELEASE}"
                val config = context.resources.configuration
                val language = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    config.locales[0].language
                } else {
                    @Suppress("DEPRECATION")
                    config.locale.language
                }
                val region = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    config.locales[0].country
                } else {
                    @Suppress("DEPRECATION")
                    config.locale.country
                }
                val deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}"
                
                val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
                val batteryStatusIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val batteryStatus = when (batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
                    BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
                    BatteryManager.BATTERY_STATUS_FULL -> "Full"
                    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "NotCharging"
                    else -> "Unknown"
                }
                
                val batteryLevel = if (batteryStatusIntent != null) {
                    val level = batteryStatusIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = batteryStatusIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    if (level >= 0 && scale > 0) {
                        val batteryScale = level.toDouble() / scale.toDouble()
                        when {
                            batteryScale == 1.0 -> "1"
                            batteryScale == 0.0 -> "0"
                            else -> {
                                val formatted = String.format("%.2f", batteryScale)
                                formatted.trimEnd('0').trimEnd('.')
                            }
                        }
                    } else {
                        "0"
                    }
                } else {
                    "0"
                }
                val response = apiService.getServerResponse(
                    p = "Jh675eYuunk85",
                    os = os,
                    lng = language,
                    loc = region,
                    deviceModel = deviceModel,
                    batteryStatus = batteryStatus,
                    batteryLevel = batteryLevel,
                    appsFlyerId = appsFlyerId
                )
                
                parseResponse(response)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
    
    private fun parseResponse(response: String): ServerResponse? {
        val hashIndex = response.indexOf('#')
        if (hashIndex == -1) {
            return null
        }
        
        val token = response.substring(0, hashIndex)
        val link = response.substring(hashIndex + 1)
        
        preferencesManager.saveToken(token)
        preferencesManager.saveLink(link)
        
        return ServerResponse(token, link)
    }
    
    fun getSavedToken(): String? = preferencesManager.getToken()
    
    fun getSavedLink(): String? = preferencesManager.getLink()
    
    fun hasToken(): Boolean = preferencesManager.getToken() != null
}

data class ServerResponse(
    val token: String,
    val link: String
)

