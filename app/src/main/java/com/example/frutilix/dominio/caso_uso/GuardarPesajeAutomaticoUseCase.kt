package com.example.frutilix.dominio.casos_uso

import com.example.frutilix.dominio.modelos.Pesaje
import com.example.frutilix.dominio.repositorio_int.PesajeRepositorio

class GuardarPesajeAutomaticoUseCase(private val repositorio: PesajeRepositorio) {
    fun ejecutar(pesaje: Pesaje, alTerminar: (Boolean) -> Unit) {
        repositorio.guardarPesaje(pesaje, alTerminar)
    }
}