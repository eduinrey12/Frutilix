package com.example.frutilix.datos.repositorios

import com.example.frutilix.dominio.modelos.Fruta
import com.example.frutilix.dominio.repositorio_int.FrutaRepositorio
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class FrutaRepositorioImpl : FrutaRepositorio {
    private val db = Firebase.firestore

    override fun obtenerFrutasEnTiempoReal(alRecibir: (List<Fruta>) -> Unit) {
        db.collection("frutas").orderBy("nombre")
            .addSnapshotListener { snapshots, _ ->
                val lista = snapshots?.map { it.toObject(Fruta::class.java).copy(id = it.id) }
                alRecibir(lista ?: emptyList())
            }
    }
}