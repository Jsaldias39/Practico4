package com.example.practico4.Data

import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    // ========== RUTAS ==========
    
    /**
     * Obtiene todas las rutas
     */
    @GET("routes")
    fun getListaRutas(): Call<List<Ruta>>
    
    /**
     * Obtiene las rutas de un usuario específico
     */
    @GET("routes/{username}")
    fun getRutasPorUsuario(@Path("username") username: String): Call<List<Ruta>>
    
    /**
     * Crea una nueva ruta
     */
    @POST("routes")
    @Headers("Content-Type: application/json", "Accept: application/json")
    fun insertarRuta(@Body ruta: Ruta): Call<Ruta>
    
    /**
     * Actualiza una ruta existente
     */
    @PUT("routes/{id}")
    @Headers("Content-Type: application/json", "Accept: application/json")
    fun actualizarRuta(@Path("id") id: Int, @Body ruta: Ruta): Call<Ruta>
    
    /**
     * Elimina una ruta
     */
    @DELETE("routes/{id}")
    @Headers("Accept: application/json")
    fun eliminarRuta(@Path("id") id: Int): Call<Void>
    
    
    // ========== PUNTOS/LOCATIONS ==========
    
    /**
     * Obtiene todos los puntos
     */
    @GET("locations")
    fun getTodosLosPuntos(): Call<List<Punto>>
    
    /**
     * Obtiene los puntos de una ruta específica
     */
    @GET("routes/{routeId}/locations")
    fun getPuntosPorRuta(@Path("routeId") routeId: Int): Call<List<Punto>>
    
    /**
     * Crea un nuevo punto
     */
    @POST("locations")
    @Headers("Content-Type: application/json", "Accept: application/json")
    fun insertarPunto(@Body punto: Punto): Call<Punto>
    
    /**
     * Actualiza un punto existente
     */
    @PUT("locations/{id}")
    @Headers("Content-Type: application/json", "Accept: application/json")
    fun actualizarPunto(@Path("id") id: Int, @Body punto: Punto): Call<Punto>
    
    /**
     * Elimina un punto
     */
    @DELETE("locations/{id}")
    @Headers("Accept: application/json")
    fun eliminarPunto(@Path("id") id: Int): Call<Void>
}
