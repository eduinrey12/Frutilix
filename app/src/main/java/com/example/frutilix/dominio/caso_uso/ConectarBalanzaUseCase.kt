package com.example.frutilix.dominio.casos_uso

import android.bluetooth.BluetoothDevice
import com.example.frutilix.dominio.repositorio_int.PesajeRepositorio

class ConectarBalanzaUseCase(private val repositorio: PesajeRepositorio) {

    fun ejecutar(dispositivo: BluetoothDevice, alResultar: (Boolean) -> Unit) {
        val exito = repositorio.conectarDispositivoFisico(dispositivo)

        if (exito) {
            alResultar(true)
        } else {
            alResultar(false)
        }
    }
}