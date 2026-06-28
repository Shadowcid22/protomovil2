package com.example.composelearn.models

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    /** 
     *  CAMBIA ESTA IP:
     *  - Si usas EMULADOR y servidor en la misma PC: "http://10.0.2.2:3000"
     *  - Si usas CELULAR REAL: Pon la IP de tu Kali (ej: "http://192.168.1.15:3000")
     *  - Asegúrate de que tu PC y el Celular estén en el mismo WiFi.
     */
    private const val BASE_URL = "http://10.0.2.2:3000"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}