package com.ceritain.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RailwayApi {
    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://ceritain-api-production.up.railway.app/api/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
