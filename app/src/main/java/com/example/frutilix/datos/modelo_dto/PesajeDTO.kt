package com.example.frutilix.datos.modelos_dto

import com.google.firebase.Timestamp

data class PesajeDTO(
    val idUsuario: String = "",
    val idFruta: String = "",
    val nombreFruta: String = "",
    val pesoRegistrado: Double = 0.0,
    val fecha: Timestamp? = null
)