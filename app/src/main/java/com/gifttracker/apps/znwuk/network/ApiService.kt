package com.gifttracker.apps.znwuk.network

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("server.php")

    suspend fun getServerResponse(
        @Query("p") p: String,
        @Query("os") os: String,
        @Query("lng") lng: String,
        @Query("loc") loc: String,
        @Query("devicemodel") deviceModel: String,
        @Query("bs") batteryStatus: String,
        @Query("bl") batteryLevel: String,
        @Query("appsflyerid") appsFlyerId: String
    ): String
}

