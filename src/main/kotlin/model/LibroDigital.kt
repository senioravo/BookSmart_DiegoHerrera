//clase hija que hereda de Libro y tiene un atributo opcional drm:boolean
class LibroDigital(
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
            estado = EstadoPrestamo.Pendiente // Mejor: indica que está listo para préstamo
            println("El libro tiene DRM, se aplica un recargo del 20%")
            (precioBase * diasPrestamo) * 1.2
        } else {
            estado = EstadoPrestamo.Error("Libro digital sin DRM no puede ser prestado")
            println("El libro no tiene DRM, no es posible prestar.")
            0.0
        }
    }
}