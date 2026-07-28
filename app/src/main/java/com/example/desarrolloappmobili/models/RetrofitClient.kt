package com.example.desarrolloappmobili.models

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    /** 
     *  CONFIGURACIÓN DE CONEXIÓN:
     *  Cambia esta URL cada vez que inicies un nuevo túnel
     */
    private const val BASE_URL = "https://terrible-dragon-60.loca.lt/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val originalRequest = chain.request().newBuilder()
                .addHeader("Bypass-Tunnel-Reminder", "true")
                .addHeader("User-Agent", "PractigoApp/1.0")
                .build()
            
            var response = chain.proceed(originalRequest)
            var tryCount = 0
            val maxRetry = 3 // Intentar hasta 3 veces automáticamente si da error 408
            
            // Si Localtunnel devuelve 408 (Timeout), reintentamos la petición
            while (!response.isSuccessful && response.code() == 408 && tryCount < maxRetry) {
                tryCount++
                response.close() // Cerramos la respuesta anterior antes de reintentar
                response = chain.proceed(originalRequest)
            }
            
            response
        }
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
