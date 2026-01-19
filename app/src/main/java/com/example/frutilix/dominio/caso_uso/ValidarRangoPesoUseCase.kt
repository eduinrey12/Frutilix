package com.example.frutilix.dominio.casos_uso

import com.example.frutilix.dominio.modelos.Fruta

class ValidarRangoPesoUseCase {

    sealed class ResultadoRango {
        object Bajo : ResultadoRango()
        object Ideal : ResultadoRango()
        object Excedente : ResultadoRango()
    }
    fun ejecutar(pesoActual: Double, fruta: Fruta): ResultadoRango {
        return when {
            pesoActual < fruta.pesoMin -> ResultadoRango.Bajo
            pesoActual > fruta.pesoMax -> ResultadoRango.Excedente
            else -> ResultadoRango.Ideal
        }
    }
}