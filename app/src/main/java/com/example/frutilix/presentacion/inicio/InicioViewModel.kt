package com.example.frutilix.presentacion.inicio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.frutilix.dominio.casos_uso.ObtenerHistorialUseCase

class InicioViewModel(private val obtenerHistorialUseCase: ObtenerHistorialUseCase) : ViewModel() {

    private val _estado = MutableLiveData<InicioEstado>()
    val estado: LiveData<InicioEstado> = _estado

    fun cargarHistorial(idUsuario: String) {
        _estado.value = InicioEstado.Cargando
        obtenerHistorialUseCase.ejecutar(idUsuario) { lista ->
            _estado.postValue(InicioEstado.Exito(lista))
        }
    }
}