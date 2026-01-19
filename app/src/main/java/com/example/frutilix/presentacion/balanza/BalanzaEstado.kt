package com.example.frutilix.presentacion.balanza

sealed class BalanzaEstado {
    object Desconectado : BalanzaEstado()
    object Conectando : BalanzaEstado()
    data class Pesando(
        val peso: Double,
        val tipoRango: Int,
        val mostrarDialogo: Boolean = false
    ) : BalanzaEstado()
    object RetirarPlato : BalanzaEstado()
}