package org.example.service

sealed class EstadoPrestamoService {
    object Disponible : EstadoPrestamoService()
    object Pendiente : EstadoPrestamoService()
    object EnPrestamo : EstadoPrestamoService()
    object Devuelto : EstadoPrestamoService()
    data class Error(val mensaje: String) : EstadoPrestamoService()
}