package com.example.frutilix.core.di

import android.content.Context
import com.example.frutilix.datos.repositorios.FrutaRepositorioImpl
import com.example.frutilix.datos.repositorios.PesajeRepositorioImpl
import com.example.frutilix.dominio.casos_uso.ConectarBalanzaUseCase
import com.example.frutilix.dominio.casos_uso.ObtenerHistorialUseCase
import com.example.frutilix.dominio.casos_uso.ValidarRangoPesoUseCase

class ContenedorDependencias(private val contexto: Context) {
    val pesajeRepositorio by lazy { PesajeRepositorioImpl() }
    val frutaRepositorio by lazy { FrutaRepositorioImpl() }
    val obtenerHistorialUseCase by lazy { ObtenerHistorialUseCase(pesajeRepositorio) }
    val validarRangoPesoUseCase by lazy { ValidarRangoPesoUseCase() }
    val conectarBalanzaUseCase by lazy { ConectarBalanzaUseCase(pesajeRepositorio) }
}