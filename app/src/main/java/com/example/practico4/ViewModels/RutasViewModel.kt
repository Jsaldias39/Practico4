package com.example.practico4.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practico4.Data.ApiClient
import com.example.practico4.Data.Ruta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RutasViewModel : ViewModel() {
    private val apiService = ApiClient.getApiService()
    
    private val _rutas = MutableStateFlow<List<Ruta>>(emptyList())
    val rutas: StateFlow<List<Ruta>> = _rutas
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    
    fun cargarTodasLasRutas() {
        _isLoading.value = true
        _error.value = null
        
        apiService.getListaRutas().enqueue(object : Callback<List<Ruta>> {
            override fun onResponse(call: Call<List<Ruta>>, response: Response<List<Ruta>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _rutas.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Error al cargar rutas: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<List<Ruta>>, t: Throwable) {
                _isLoading.value = false
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
    
    fun cargarRutasDeUsuario(username: String) {
        _isLoading.value = true
        _error.value = null
        
        apiService.getRutasPorUsuario(username).enqueue(object : Callback<List<Ruta>> {
            override fun onResponse(call: Call<List<Ruta>>, response: Response<List<Ruta>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _rutas.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Error al cargar rutas: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<List<Ruta>>, t: Throwable) {
                _isLoading.value = false
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
    
    fun crearRuta(nombre: String, username: String, onSuccess: () -> Unit) {
        val nuevaRuta = Ruta(name = nombre, username = username)
        
        apiService.insertarRuta(nuevaRuta).enqueue(object : Callback<Ruta> {
            override fun onResponse(call: Call<Ruta>, response: Response<Ruta>) {
                if (response.isSuccessful) {
                    cargarRutasDeUsuario(username)
                    onSuccess()
                } else {
                    _error.value = "Error al crear ruta: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<Ruta>, t: Throwable) {
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
    
    fun actualizarRuta(id: Int, nombre: String, username: String, onSuccess: () -> Unit) {
        val rutaActualizada = Ruta(id = id, name = nombre, username = username)
        
        apiService.actualizarRuta(id, rutaActualizada).enqueue(object : Callback<Ruta> {
            override fun onResponse(call: Call<Ruta>, response: Response<Ruta>) {
                if (response.isSuccessful) {
                    cargarRutasDeUsuario(username)
                    onSuccess()
                } else {
                    _error.value = "Error al actualizar ruta: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<Ruta>, t: Throwable) {
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
    
    fun eliminarRuta(id: Int, username: String) {
        apiService.eliminarRuta(id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    cargarRutasDeUsuario(username)
                } else {
                    _error.value = "Error al eliminar ruta: ${response.code()}"
                }
            }
            
            override fun onFailure(call: Call<Void>, t: Throwable) {
                _error.value = "Error de conexión: ${t.message}"
            }
        })
    }
}
