package com.example.practico4.ViewModels

import androidx.lifecycle.ViewModel
import com.example.practico4.Data.ApiClient
import com.example.practico4.Data.Punto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PuntosViewModel : ViewModel() {
    private val apiService = ApiClient.getApiService()
    
    private val _puntos = MutableStateFlow<List<Punto>>(emptyList())
    val puntos: StateFlow<List<Punto>> = _puntos
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    
    fun cargarPuntosPorRuta(rutaId: Int) {
        _isLoading.value = true
        _error.value = null
        
        apiService.getPuntosPorRuta(rutaId).enqueue(object : Callback<List<Punto>> {
            override fun onResponse(call: Call<List<Punto>>, response: Response<List<Punto>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _puntos.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Error al cargar puntos: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<List<Punto>>, t: Throwable) {
                _isLoading.value = false
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
    
    fun agregarPunto(latitud: String, longitud: String, rutaId: Int, onSuccess: () -> Unit) {
        val nuevoPunto = Punto(
            latitude = latitud,
            longitude = longitud,
            routeId = rutaId
        )
        
        apiService.insertarPunto(nuevoPunto).enqueue(object : Callback<Punto> {
            override fun onResponse(call: Call<Punto>, response: Response<Punto>) {
                if (response.isSuccessful) {
                    cargarPuntosPorRuta(rutaId)
                    onSuccess()
                } else {
                    _error.value = "Error al agregar punto: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<Punto>, t: Throwable) {
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
    
    fun actualizarPunto(id: Int, latitud: String, longitud: String, rutaId: Int, onSuccess: () -> Unit) {
        val puntoActualizado = Punto(
            id = id,
            latitude = latitud,
            longitude = longitud,
            routeId = rutaId
        )
        
        apiService.actualizarPunto(id, puntoActualizado).enqueue(object : Callback<Punto> {
            override fun onResponse(call: Call<Punto>, response: Response<Punto>) {
                if (response.isSuccessful) {
                    cargarPuntosPorRuta(rutaId)
                    onSuccess()
                } else {
                    _error.value = "Error al actualizar punto: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<Punto>, t: Throwable) {
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
    
    fun eliminarPunto(id: Int, rutaId: Int) {
        apiService.eliminarPunto(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    cargarPuntosPorRuta(rutaId)
                } else {
                    _error.value = "Error al eliminar punto: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<Void>, t: Throwable) {
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
}
