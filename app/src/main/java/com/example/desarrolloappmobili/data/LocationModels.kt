package com.example.desarrolloappmobili.data

import com.google.gson.annotations.SerializedName

// Modelos para Country State City API
data class Country(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("iso2") val iso2: String
)

data class State(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("iso2") val iso2: String
)

data class City(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("state_code") val stateCode: String? = null
)
