package com.example.frutilix.datos.fuentes_datos

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.util.UUID
import kotlin.concurrent.thread

class BluetoothDataSource {
    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private var estaEscuchando = false

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    @SuppressLint("MissingPermission")
    fun conectarFisicamente(device: BluetoothDevice): Boolean {
        return try {
            socket?.close()
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket?.connect()
            outputStream = socket?.outputStream
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }


    fun iniciarLectura(alRecibirPeso: (String) -> Unit) {
        if (socket == null) return

        estaEscuchando = true

        thread {
            try {
                val reader = BufferedReader(InputStreamReader(socket?.inputStream))

                while (estaEscuchando) {
                    val linea = reader.readLine()

                    if (linea != null) {
                        alRecibirPeso(linea)
                    }
                }
            } catch (e: Exception) {
                estaEscuchando = false
                e.printStackTrace()
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun enviarComandoEncerar() {
        thread {
            try {
                outputStream?.write("ENCERAR\n".toByteArray())
                outputStream?.flush()
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

}