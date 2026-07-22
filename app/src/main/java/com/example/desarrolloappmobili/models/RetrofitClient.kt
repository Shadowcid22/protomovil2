package com.example.desarrolloappmobili.models

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    /** 
     *  CONFIGURACIÓN DE CONEXIÓN:
     *  - SIN IP (Localtunnel): "https://practigo-app.loca.lt/"
     */
    private const val BASE_URL = "https://practigo-app.loca.lt/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
