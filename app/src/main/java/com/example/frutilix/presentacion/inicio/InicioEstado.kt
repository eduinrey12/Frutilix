package com.example.frutilix.presentacion.inicio

import com.example.frutilix.dominio.modelos.Pesaje

sealed class InicioEstado {
    object Cargando : InicioEstado()
    data class Exito(val lista: List<Pair<Pesaje, Boolean>>) : InicioEstado()
    data class Error(val mensaje: String) : InicioEstado()
}