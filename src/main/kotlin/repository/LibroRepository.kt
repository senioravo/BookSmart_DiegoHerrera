package repository
import org.example.model.Libro
import org.example.model.LibroDigital
import org.example.model.LibroFisico

//clase LibroRepository con una lista mutable de libros (List<Libro>) y funciones para agregar, eliminar, buscar y listar libros
public class LibroRepository {
    private val libros: MutableList<Libro> = mutableListOf()

    fun agregarLibro(libro: Libro) {
        libros.add(libro)
        println("Libro '${libro.titulo}' agregado al repositorio.")
    }

    fun buscarLibro(isbn: Int): Libro? {
        return libros.find { it.isbn == isbn }
    }

    fun eliminarLibro(isbn: Int): Boolean {
        val libro = buscarLibro(isbn)
        return if (libro != null) {
            libros.remove(libro)
            println("Libro '${libro.titulo}' eliminado del repositorio.")
            true
        } else {
            println("Libro con ISBN '$isbn' no encontrado en el repositorio.")
            false
        }
    }

    fun listarLibros(): List<Libro> {
        return libros
    }
}
