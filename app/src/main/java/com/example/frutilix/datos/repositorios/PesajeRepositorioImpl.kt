package com.example.frutilix.datos.repositorios

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import com.example.frutilix.core.utilidades.CalculosPeso
import com.example.frutilix.datos.fuentes_datos.FirebaseDataSource
import com.example.frutilix.datos.fuentes_datos.BluetoothDataSource // Importante
import com.example.frutilix.datos.mapeadores.aPesaje
import com.example.frutilix.dominio.modelos.Pesaje
import com.example.frutilix.dominio.repositorio_int.PesajeRepositorio
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source

class PesajeRepositorioImpl : PesajeRepositorio {

    private val firebaseSource = FirebaseDataSource()

    private val bluetoothSource = BluetoothDataSource()

    private var listener: ListenerRegistration? = null

    override fun guardarPesaje(pesaje: Pesaje, alTerminar: (Boolean) -> Unit) {
        firebaseSource.guardarPesaje(pesaje, alTerminar)
    }

    override fun conectarDispositivoFisico(device: BluetoothDevice): Boolean {
        return bluetoothSource.conectarFisicamente(device)
    }

    override fun iniciarMonitoreoBalanza(alRecibirPeso: (Double) -> Unit) {
        bluetoothSource.iniciarLectura { textoCrudo ->
            val pesoLimpio = CalculosPeso.limpiarPeso(textoCrudo)
            if (pesoLimpio != null) {
                alRecibirPeso(pesoLimpio)
            }
        }
    }

    override fun obtenerHistorial(alRecibir: (List<Pair<Pesaje, Boolean>>) -> Unit) {
        val query = firebaseSource.obtenerColeccion()
            .orderBy("fecha", Query.Direction.DESCENDING)

        listener = query.addSnapshotListener(MetadataChanges.INCLUDE) { snapshots, _ ->
            val lista = snapshots?.map { doc ->
                Pair(doc.aPesaje(), doc.metadata.hasPendingWrites())
            } ?: emptyList()
            alRecibir(lista)
        }
    }

    override fun sincronizarFantasmas(idUsuario: String) {
        firebaseSource.obtenerColeccion()
            .whereEqualTo("idUsuario", idUsuario)
            .get(Source.SERVER)
    }

    override fun detenerLectura() {
        listener?.remove()
    }

    override fun enviarComandoEncerar() {
        bluetoothSource.enviarComandoEncerar()
    }
}