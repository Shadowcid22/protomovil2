package com.example.composelearn.models

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // REEMPLAZA ESTO por la IP real de tu Kali.
    // ¡Asegúrate de mantener el http:// y el puerto :3000!
    private const val BASE_URL = "http://192.168.1.12:3000"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}