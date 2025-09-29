package service

import org.example.model.Libro
import org.example.model.LibroDigital
import org.example.model.LibroFisico
import org.example.service.EstadoPrestamoService
import repository.LibroRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.awt.print.Printable

open class GestorPrestamos(private val repositorio: LibroRepository) {

    // Función inicializadora del repositorio con datos de prueba
    fun inicializarDatosPrueba() {
        println("Inicializando repositorio de libros...")
        
        val libroFisico1 = LibroFisico(1001, "Estructuras de Datos", "Goodrich", 12990.0, diasPrestamo=7, peso=0.8, esReferencia=false)
        val libroFisico2 = LibroFisico(1002, "Diccionario Enciclopédico", "Varios", 15990.0, diasPrestamo=0, peso=1.5, esReferencia=true)
        val libroDigital1 = LibroDigital(2001, "Programación en Kotlin", "JetBrains", 9990.0, diasPrestamo=10, drm=true)
        val libroDigital2 = LibroDigital(2002, "Algoritmos Básicos", "Cormen", 11990.0, diasPrestamo=10, drm=false)
        
        // Agregar libros al repositorio
        repositorio.agregarLibro(libroFisico1)
        repositorio.agregarLibro(libroFisico2)
        repositorio.agregarLibro(libroDigital1)
        repositorio.agregarLibro(libroDigital2)
        
        println("Repositorio inicializado con ${repositorio.listarLibros().size} libros.\n")
    }

    // Función para mostrar el catálogo de libros
    fun verCatalogo() {
        println("\n=== CATÁLOGO DE LIBROS ===")
        val libros = repositorio.listarLibros()

        if (libros.isEmpty()) {
            println("No hay libros en el repositorio.")
            return
        }

        libros.forEachIndexed { index, libro ->
            val tipo = when (libro) {
                is LibroDigital -> if (libro.drm) "Digital (DRM)" else "Digital (Sin DRM)"
                is LibroFisico -> if (libro.esReferencia) "Físico (Referencia)" else "Físico"
                else -> "Desconocido"
            }

            println("${index + 1}. [${libro.isbn}] ${libro.titulo}")
            println("   Autor: ${libro.autor}")
            println("   Tipo: $tipo")
            println("   Precio base: $${libro.precioBase}")
            println("   Estado: ${libro.estado}")
            println()
        }
    }

    // Función para buscar libro por ISBN
    fun buscarLibro() {
        println("\nIngrese el ISBN del libro a buscar:")
        val isbn = readLine()?.toIntOrNull()

        if (isbn == null) {
            println("ISBN inválido.")
            return
        }

        val libro = repositorio.buscarLibro(isbn)
        if (libro != null) {
            println("\n=== LIBRO ENCONTRADO ===")
            mostrarDetalleLibro(libro)
        } else {
            println("Libro con ISBN $isbn no encontrado.")
        }
    }

    // Función para calcular precio de préstamo
    fun calcularPrestamo() {
        println("\nIngrese el ISBN del libro para calcular préstamo:")
        val isbn = readLine()?.toIntOrNull()

        if (isbn == null) {
            println("ISBN inválido.")
            return
        }

        val libro = repositorio.buscarLibro(isbn)
        if (libro != null) {
            val precio = libro.calcularPrecioPrestamo()
            println("\nPrecio calculado: $${String.format(java.util.Locale.US, "%.2f", precio)}")
            
            val estadoActual = libro.estado
            when (estadoActual) {
                is EstadoPrestamoService.Error -> {
                    println("[ERROR] ${estadoActual.mensaje}")
                    println("El libro no esta disponible para prestamo.\n")
                }
                EstadoPrestamoService.Pendiente -> {
                    println("[PENDIENTE] Libro en proceso de prestamo")
                    println("Estado: Listo para ser prestado.\n")
                }
                EstadoPrestamoService.Disponible -> {
                    println("[DISPONIBLE] Libro disponible para prestamo")
                    println("Estado: Puede ser prestado inmediatamente.\n")
                }
                EstadoPrestamoService.EnPrestamo -> {
                    println("[EN PRESTAMO] Libro actualmente prestado")
                    println("Estado: No disponible hasta devolucion.\n")
                }
                EstadoPrestamoService.Devuelto -> {
                    println("[DEVUELTO] Libro recientemente devuelto")
                    println("Estado: Procesando para nueva disponibilidad.\n")
                }
                else -> {
                    println("[ESTADO] ${estadoActual}")
                    println("Informacion: Estado no reconocido.\n")
                }
            }
        } else {
            println("Libro con ISBN $isbn no encontrado.\n")
        }
    }

    // Función para mostrar estadísticas detalladas
    fun verEstadisticas() {
        val libros = repositorio.listarLibros()
        
        if (libros.isEmpty()) {
            println("\n=== ESTADÍSTICAS ===")
            println("No hay libros en el repositorio.")
            return
        }

        // Estadísticas generales
        val digitales = libros.filterIsInstance<LibroDigital>()
        val fisicos = libros.filterIsInstance<LibroFisico>()
        
        println("\n=== ESTADÍSTICAS GENERALES ===")
        println("Total de libros: ${libros.size}")
        println("Libros digitales: ${digitales.size}")
        println("Libros físicos: ${fisicos.size}")
        
        // Valor total del inventario
        val valorTotalInventario = libros.sumOf { it.precioBase }
        println("Valor total del inventario: $${String.format(java.util.Locale.US, "%.2f", valorTotalInventario)}")

        // Filtros por estado
        val disponibles = libros.filter { it.estado == EstadoPrestamoService.Disponible }
        val enPrestamo = libros.filter { it.estado == EstadoPrestamoService.EnPrestamo }
        val pendientes = libros.filter { it.estado == EstadoPrestamoService.Pendiente }
        val devueltos = libros.filter { it.estado == EstadoPrestamoService.Devuelto }
        val conError = libros.filter { it.estado is EstadoPrestamoService.Error }

        println("\n=== RESUMEN POR ESTADO ===")
        println("- Disponibles: ${disponibles.size}")
        println("- En préstamo: ${enPrestamo.size}")
        println("- Pendientes: ${pendientes.size}")
        println("- Devueltos: ${devueltos.size}")
        println("- Con error: ${conError.size}")

        // Detalles de libros DISPONIBLES
        if (disponibles.isNotEmpty()) {
            println("\n=== LIBROS DISPONIBLES ===")
            disponibles.map { "[${it.isbn}] ${it.titulo} - ${it.autor}" }
                      .forEach { println("  $it") }
            val valorDisponibles = disponibles.sumOf { it.precioBase }
            println("  Valor total disponible: $${String.format(java.util.Locale.US, "%.2f", valorDisponibles)}")
        }

        // Detalles de libros EN PRÉSTAMO
        if (enPrestamo.isNotEmpty()) {
            println("\n=== LIBROS EN PRÉSTAMO ===")
            enPrestamo.map { "[${it.isbn}] ${it.titulo} - ${it.autor} (${it.diasPrestamo} días)" }
                     .forEach { println("  $it") }
            val ingresosPorPrestamos = enPrestamo.sumOf { it.calcularPrecioPrestamo() }
            println("  Ingresos por préstamos actuales: $${String.format(java.util.Locale.US, "%.2f", ingresosPorPrestamos)}")
        }

        // Detalles de libros PENDIENTES
        if (pendientes.isNotEmpty()) {
            println("\n=== LIBROS PENDIENTES ===")
            pendientes.map { "[${it.isbn}] ${it.titulo} - ${it.autor}" }
                     .forEach { println("  $it") }
        }

        // Detalles de libros DEVUELTOS
        if (devueltos.isNotEmpty()) {
            println("\n=== LIBROS DEVUELTOS ===")
            devueltos.map { "[${it.isbn}] ${it.titulo} - ${it.autor}" }
                    .forEach { println("  $it") }
        }

        // Detalles de libros CON ERROR
        if (conError.isNotEmpty()) {
            println("\n=== LIBROS CON ERROR ===")
            conError.forEach { libro ->
                val error = libro.estado as EstadoPrestamoService.Error
                println("  [${libro.isbn}] ${libro.titulo} - ERROR: ${error.mensaje}")
            }
        }

        // Estadísticas adicionales por tipo
        println("\n=== ESTADÍSTICAS POR TIPO ===")
        
        // Libros digitales con/sin DRM
        val digitalesConDRM = digitales.filter { it.drm }
        val digitalesSinDRM = digitales.filter { !it.drm }
        println("Digitales con DRM: ${digitalesConDRM.size}")
        println("Digitales sin DRM: ${digitalesSinDRM.size}")
        
        // Libros físicos de referencia vs prestables
        val fisicosReferencia = fisicos.filter { it.esReferencia }
        val fisicosPrestables = fisicos.filter { !it.esReferencia }
        println("Físicos de referencia: ${fisicosReferencia.size}")
        println("Físicos prestables: ${fisicosPrestables.size}")
        
        // Peso total de libros físicos
        val pesoTotal = fisicos.sumOf { it.peso }
        println("Peso total libros físicos: ${String.format(java.util.Locale.US, "%.2f", pesoTotal)} kg")
        
        println()
    }

    // Función auxiliar para mostrar detalles de un libro
    fun mostrarDetalleLibro(libro: Libro) {
        println("ISBN: ${libro.isbn}")
        println("Título: ${libro.titulo}")
        println("Autor: ${libro.autor}")
        println("Precio base: $${libro.precioBase}")
        println("Días de préstamo: ${libro.diasPrestamo}")
        println("Estado: ${libro.estado}")

        when (libro) {
            is LibroDigital -> {
                println("DRM: ${if (libro.drm) "Sí" else "No"}")
            }
            is LibroFisico -> {
                println("Peso: ${libro.peso} kg")
                println("Es referencia: ${if (libro.esReferencia) "Sí" else "No"}")
            }
        }
        println()
    }

    fun solicitarPrestamo() {

        println("Ingrese el ISBN del libro para solicitar préstamo:")
        val isbn = readLine()?.toIntOrNull()

        if (isbn == null) {
            println("ISBN inválido.")
            return
        } else {
            val libro = repositorio.buscarLibro(isbn)
            if (libro != null && libro.estado == EstadoPrestamoService.Disponible) {
                println("El libro '${libro.titulo}' está disponible para préstamo.")
                println("Ingrese cantidad de dias para el préstamo:")
                val diasPrestamo = readLine()?.toIntOrNull()
                if (diasPrestamo == null || diasPrestamo <= 0) {
                    println("Cantidad de días inválida.")
                    return
                } else {
                    libro.diasPrestamo = diasPrestamo
                }
                println("Ingrese tipo de cliente\n(1) Estudiante\n(2) Docente\n(3) Externo")
                val tipoCliente = readLine()?.toIntOrNull()
                var precioConDescuento: Double
                precioConDescuento = 0.0
                when (tipoCliente) {
                    1 -> {
                        println("Tipo de cliente: Estudiante")
                        var descuento = 0.1
                        precioConDescuento = libro.calcularPrecioPrestamo() * (1 - descuento)
                        println("Precio con descuento: $${String.format(java.util.Locale.US, "%.2f", precioConDescuento)}")
                    }
                    2 -> {
                        println("Tipo de cliente: Docente")
                        var descuento = 0.15
                        precioConDescuento = libro.calcularPrecioPrestamo() * (1 - descuento)
                        println("Precio con descuento: $${String.format(java.util.Locale.US, "%.2f", precioConDescuento)}")
                    }
                    3 -> {
                        println("Tipo de cliente: Externo")
                        var descuento = 0.0
                        precioConDescuento = libro.calcularPrecioPrestamo() * (1 - descuento)
                        println("Precio sin descuento: $${String.format(java.util.Locale.US, "%.2f", precioConDescuento)}")
                    }
                    else -> {
                        println("Tipo de cliente inválido.")
                        return
                    }
                }
                
                println("Confirmar préstamo? (s/n)")
                val confirmar = readLine()
                if (confirmar.equals("s", ignoreCase = true)) {
                    // Ejecutar la función suspendida usando runBlocking
                    val resultado = runBlocking {
                        confirmarPrestamoConDelay(libro)
                    }
                    
                    if (resultado) {
                        // El estado ya fue actualizado en confirmarPrestamoConDelay()
                        println("------------------------------------")
                        println("------------------------------------")
                        println("Préstamo confirmado para el libro '${libro.titulo}'.")
                        println("SUBTOTAL: \t\t\t\t$${String.format(java.util.Locale.US, "%.2f", libro.calcularPrecioPrestamo())}")
                        println("DESCUENTO: \t\t\t-\t$${String.format(java.util.Locale.US, "%.2f", libro.calcularPrecioPrestamo() - precioConDescuento)}")
                        println("-  -  -  -  -  -  -  -  -  -  -  -  -")
                        println("TOTAL A PAGAR: \t\t\t$${String.format(java.util.Locale.US, "%.2f", precioConDescuento)}")
                        
                        // Estado actualizado correctamente
                    } else {
                        println("No se pudo confirmar el préstamo debido a un error del sistema.")
                        return
                    }
                    
                } else {
                    println("Préstamo cancelado.")
                }
            } else if (libro != null) {
                println("El libro '${libro.titulo}' no está disponible para préstamo. Estado actual: ${libro.estado}")
            } else {
                println("Libro con ISBN $isbn no encontrado.")
            }
            
        }
        


    }

    // Función suspendida que simula el proceso de confirmación del préstamo
    suspend fun confirmarPrestamoConDelay(libro: Libro): Boolean {
        println("\n[SISTEMA] Iniciando proceso de confirmación del préstamo...")
        println("[SISTEMA] Verificando disponibilidad del libro...")
        
        // Simular verificación inicial (1 segundo)
        delay(1000)
        print(".")
        
        println("\n[SISTEMA] Validando datos del cliente...")
        delay(800)
        print(".")
        
        println("\n[SISTEMA] Procesando transacción...")
        delay(1200)
        print(".")
        
        println("\n[SISTEMA] Actualizando base de datos...")
        delay(600)
        print(".")
        
        println("\n[SISTEMA] Generando comprobante...")
        delay(400)
        print(".")
        
        // Simular posible fallo aleatorio (5% de probabilidad)
        val exito = (1..100).random() > 5
        
        delay(500)
        
        if (exito) {
            println("\n\n[EXITO] Préstamo confirmado exitosamente!")
            libro.estado = EstadoPrestamoService.EnPrestamo
            println("[SISTEMA] El libro '${libro.titulo}' ha sido asignado.")
            return true
        } else {
            println("\n\n[ERROR] Error en el sistema. No se pudo procesar el préstamo.")
            libro.estado = EstadoPrestamoService.Error("Error de sistema durante confirmación")
            println("[SISTEMA] Por favor, intente nuevamente más tarde.")
            return false
        }
    }

}