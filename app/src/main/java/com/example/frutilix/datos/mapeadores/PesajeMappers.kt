package com.example.frutilix.datos.mapeadores

import com.example.frutilix.datos.modelos_dto.PesajeDTO
import com.example.frutilix.dominio.modelos.Pesaje
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

fun DocumentSnapshot.aPesaje(): Pesaje {
    val dto = this.toObject(PesajeDTO::class.java)
    return Pesaje(
        id = this.id,
        idUsuario = dto?.idUsuario ?: "",
        idFruta = dto?.idFruta ?: "",
        nombreFruta = dto?.nombreFruta ?: "",
        pesoRegistrado = dto?.pesoRegistrado ?: 0.0,
        fecha = dto?.fecha ?: Timestamp.now()
    )
}