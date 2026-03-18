package com.tv.network.api

import com.tv.network.models.JsonMain
import retrofit2.Response
import retrofit2.http.GET

interface API {

    @GET("haiti-android.json")
    suspend fun getJsonData(): Response<JsonMain>
}