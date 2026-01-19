package com.example.frutilix.dominio.modelos

data class Fruta(
    val id: String = "",
    val nombre: String = "",
    val idCategoria: String = "",
    val pesoMin: Double = 0.0,
    val pesoMax: Double = 0.0
){
    override fun toString(): String = nombre
}