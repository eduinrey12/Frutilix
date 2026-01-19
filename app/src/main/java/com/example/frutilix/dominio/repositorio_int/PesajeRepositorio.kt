package com.example.frutilix.dominio.repositorio_int

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import com.example.frutilix.dominio.modelos.Pesaje

interface PesajeRepositorio {
    fun guardarPesaje(pesaje: Pesaje, alTerminar: (Boolean) -> Unit)
    fun obtenerHistorial(alRecibir: (List<Pair<Pesaje, Boolean>>) -> Unit)
    fun detenerLectura()
    fun sincronizarFantasmas(idUsuario: String)
    fun enviarComandoEncerar()
    fun iniciarMonitoreoBalanza(alRecibirPeso: (Double) -> Unit)
    fun conectarDispositivoFisico(device: BluetoothDevice): Boolean
}