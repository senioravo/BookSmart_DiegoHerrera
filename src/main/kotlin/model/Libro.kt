package org.example.model

import org.example.service.EstadoPrestamoService

// clase base open libro con atributos titulo, autor, precioBase, diasPrestamo y el atributo opcional drm:boolean
open class Libro(
    val isbn: Int,
    val titulo: String,
    val autor: String,
    val precioBase: Double,
    var diasPrestamo: Int
) {
    var estado: EstadoPrestamoService = EstadoPrestamoService.Disponible
    // funcion calcularPrecioPrestamo que devuelve el precioBase multiplicado por los diasPrestamo
    open fun calcularPrecioPrestamo(): Double {
        return precioBase +  (diasPrestamo*390)
    }
}