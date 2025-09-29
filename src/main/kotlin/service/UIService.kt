package service

class UIService(private val gestorPrestamos: GestorPrestamos) {
    fun programaPrincipal() {
        var cont = 0
        while (cont != 1) {
            println("------------------------------------")
            println("------------------------------------")
            println("Bienvenido a Book Smart")
            println("1) Ver catalogo de libros")
            println("2) Buscar libro por ISBN")
            println("3) Calcular precio de préstamo")
            println("4) Ver estadísticas")
            println("5) Solicitar préstamo de libro")
            println("6) Salir")
            println("Digite numero de opción:")
            val opcion = readLine().toString()

            when (opcion) {
                "1" -> gestorPrestamos.verCatalogo()
                "2" -> gestorPrestamos.buscarLibro()
                "3" -> gestorPrestamos.calcularPrestamo()
                "4" -> gestorPrestamos.verEstadisticas()
                "5" -> gestorPrestamos.solicitarPrestamo()
                "6" -> {
                    println("Gracias por usar BOOK SMART")
                    cont = 1
                }
                else -> println("Opción no válida")
            }
        }
    }
}