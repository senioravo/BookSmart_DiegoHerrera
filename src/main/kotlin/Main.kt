import org.example.model.Libro
import org.example.model.LibroFisico
import org.example.model.LibroDigital
import repository.LibroRepository
import service.GestorPrestamos
import service.UIService
import org.example.service.EstadoPrestamoService

// Repositorio global para manejar los libros
val repositorio = LibroRepository()
val libroService = GestorPrestamos(repositorio)
val uiService = UIService(libroService)

fun main (){
    // Inicializar datos solo una vez al inicio
    libroService.inicializarDatosPrueba()
    uiService.programaPrincipal()
}
