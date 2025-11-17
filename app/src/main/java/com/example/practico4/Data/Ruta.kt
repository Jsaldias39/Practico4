package com.example.practico4.Data

import com.google.gson.annotations.SerializedName

data class Ruta(
    @SerializedName("id")
    val id: Int? = null,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("username")
    val username: String
)
