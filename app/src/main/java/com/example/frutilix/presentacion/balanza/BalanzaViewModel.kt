package com.example.frutilix.presentacion.balanza

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.frutilix.dominio.casos_uso.ConectarBalanzaUseCase
import com.example.frutilix.dominio.casos_uso.ValidarRangoPesoUseCase
import com.example.frutilix.dominio.modelos.Fruta
import com.example.frutilix.dominio.repositorio_int.PesajeRepositorio

class BalanzaViewModel(
    private val validarRango: ValidarRangoPesoUseCase,
    private val conectarUseCase: ConectarBalanzaUseCase,
    private val repositorio: PesajeRepositorio
) : ViewModel() {

    val estado = MutableLiveData<BalanzaEstado>()
    val nombreDispositivo = MutableLiveData<String>()
    val errorConexion = MutableLiveData<String>()
    private var frutaActual: Fruta? = null
    private var esperandoRetiro = false

    fun actualizarFrutaSeleccionada(fruta: Fruta) {
        this.frutaActual = fruta
    }

    @SuppressLint("MissingPermission")
    fun conectarBalanza(device: BluetoothDevice) {
        conectarUseCase.ejecutar(device) { exito ->
            if (exito) {
                nombreDispositivo.postValue(device.name)

                repositorio.iniciarMonitoreoBalanza { peso ->
                    procesarNuevoPeso(peso, frutaActual)
                }
            } else {
                errorConexion.postValue("No se pudo conectar a ${device.name}")
            }
        }
    }

    fun procesarNuevoPeso(peso: Double, fruta: Fruta?) {
        if (esperandoRetiro) {
            if (peso < 0.05) {
                esperandoRetiro = false
                estado.postValue(BalanzaEstado.Desconectado)
            }
            return
        }

        if (fruta == null) {
            estado.postValue(BalanzaEstado.Pesando(peso, 0, false))
            return
        }

        if (peso < 0.05) {
            estado.postValue(BalanzaEstado.Pesando(peso, 0, false))
            return
        }

        val resultado = validarRango.ejecutar(peso, fruta)
        when (resultado) {
            is ValidarRangoPesoUseCase.ResultadoRango.Ideal -> estado.postValue(BalanzaEstado.Pesando(peso, 2, true))
            is ValidarRangoPesoUseCase.ResultadoRango.Bajo -> estado.postValue(BalanzaEstado.Pesando(peso, 1, false))
            is ValidarRangoPesoUseCase.ResultadoRango.Excedente -> estado.postValue(BalanzaEstado.Pesando(peso, 3, false))
        }
    }

    fun confirmarGuardadoYNotificarRetiro() {
        esperandoRetiro = true
        estado.postValue(BalanzaEstado.RetirarPlato)
    }
}