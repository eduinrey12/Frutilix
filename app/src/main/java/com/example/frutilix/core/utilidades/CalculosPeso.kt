package com.example.frutilix.core.utilidades

import java.util.Locale

object CalculosPeso {
    fun limpiarPeso(datos: String): Double? {
        return datos.trim()
            .replace(",", ".")
            .toDoubleOrNull()
    }

    fun formatearPeso(peso: Double): String {
        return String.format(Locale.US, "%.2f", peso)
    }
}