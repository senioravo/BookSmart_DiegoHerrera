package org.example.model
import org.example.service.EstadoPrestamoService

//clase hija que hereda de Libro y tiene un atributo opcional drm:boolean
open class LibroDigital(
    isbn: Int,
    titulo: String,
    autor: String,
    precioBase: Double,
    diasPrestamo: Int,
    val drm: Boolean
) : Libro(isbn, titulo, autor, precioBase, diasPrestamo) {
    //funcion por describir
    override fun calcularPrecioPrestamo(): Double {
        return if (drm) {
            // Solo calcular el precio, no cambiar el estado
            (precioBase + (diasPrestamo * 390)) * 1.2
        } else {
            // Solo retornar 0, no cambiar el estado
            0.0
        }
    }
}