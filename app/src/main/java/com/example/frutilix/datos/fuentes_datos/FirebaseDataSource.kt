package com.example.frutilix.datos.fuentes_datos

import com.example.frutilix.dominio.modelos.Pesaje
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class FirebaseDataSource {
    private val db = Firebase.firestore

    fun guardarPesaje(pesaje: Pesaje, alTerminar: (Boolean) -> Unit) {
        val datos = hashMapOf(
            "idUsuario" to pesaje.idUsuario,
            "idFruta" to pesaje.idFruta,
            "nombreFruta" to pesaje.nombreFruta,
            "pesoRegistrado" to pesaje.pesoRegistrado,
            "fecha" to FieldValue.serverTimestamp()
        )
        db.collection("pesajes").add(datos)
            .addOnCompleteListener { alTerminar(it.isSuccessful) }
    }

    fun obtenerColeccion() = db.collection("pesajes")
}