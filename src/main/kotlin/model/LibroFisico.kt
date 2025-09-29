package org.example.model

import org.example.service.EstadoPrestamoService

//clase hija libroFisico que hereda de libro y puede ser referencia o no
class LibroFisico(
    isbn: Int,
    titulo: String,
    autor: String,
    precioBase: Double,
    diasPrestamo: Int,
    val peso: Double,
    val esReferencia: Boolean
) : Libro(isbn, titulo, autor, precioBase, diasPrestamo) {
    //funcion por describir
    override fun calcularPrecioPrestamo(): Double {
        return if (esReferencia) {
            // No cambiar el estado, solo retornar 0 si es de referencia
            0.0
        } else {
            // Solo calcular el precio, no cambiar el estado
            precioBase + (diasPrestamo * 390) + (peso * 1000)
        }
    }
}