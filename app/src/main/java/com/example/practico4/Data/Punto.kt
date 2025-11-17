package com.example.practico4.Data

import com.google.gson.annotations.SerializedName

data class Punto(
    @SerializedName("id")
    val id: Int? = null,
    
    @SerializedName("latitude")
    val latitude: String,
    
    @SerializedName("longitude")
    val longitude: String,
    
    @SerializedName("route_id")
    val routeId: Int
)
