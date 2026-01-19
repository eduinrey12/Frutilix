package com.example.frutilix.dominio.modelos

import com.google.firebase.Timestamp

data class Pesaje(
    val id: String = "",
    val idUsuario: String = "",
    val idFruta: String = "",
    val nombreFruta: String = "",
    val pesoRegistrado: Double = 0.0,
    val fecha: Timestamp = Timestamp.now()
)