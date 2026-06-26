package com.example.desarrolloappmobili.data

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

interface LocationService {
    @GET("v1/countries")
    suspend fun getCountries(
        @Header("X-CSCAPI-KEY") apiKey: String
    ): List<Country>

    @GET("v1/countries/{ciso}/states")
    suspend fun getStates(
        @Header("X-CSCAPI-KEY") apiKey: String,
        @Path("ciso") countryIso: String
    ): List<State>

    @GET("v1/countries/{ciso}/states/{siso}/cities")
    suspend fun getCitiesByState(
        @Header("X-CSCAPI-KEY") apiKey: String,
        @Path("ciso") countryIso: String,
        @Path("siso") stateIso: String
    ): List<City>

    @GET("v1/countries/{ciso}/cities")
    suspend fun getCitiesByCountry(
        @Header("X-CSCAPI-KEY") apiKey: String,
        @Path("ciso") countryIso: String
    ): List<City>
}
