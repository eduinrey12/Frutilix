package com.example.frutilix.dominio.repositorio_int

import com.example.frutilix.dominio.modelos.Fruta

interface FrutaRepositorio {
    fun obtenerFrutasEnTiempoReal(alRecibir: (List<Fruta>) -> Unit)
}