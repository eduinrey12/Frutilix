package com.example.frutilix.dominio.casos_uso

import com.example.frutilix.dominio.modelos.Pesaje
import com.example.frutilix.dominio.repositorio_int.PesajeRepositorio

class ObtenerHistorialUseCase(private val repositorio: PesajeRepositorio) {
    fun ejecutar(idUsuario: String, alRecibir: (List<Pair<Pesaje, Boolean>>) -> Unit) {
        repositorio.sincronizarFantasmas(idUsuario)

        repositorio.obtenerHistorial(alRecibir)
    }
}