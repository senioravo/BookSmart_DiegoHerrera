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
            estado = EstadoPrestamo.Error("Libro de referencia no puede ser prestado")
            println("El libro es solo de referencia, no es posible prestar.")
            0.0
        } else {
            estado = EstadoPrestamo.Disponible
            println("Calculando precio con peso adicional.")
            (precioBase * diasPrestamo) + peso * 1000
        }
    }
}