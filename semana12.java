public final class Libro {
    private final String isbn;
    private final String titulo;
    private final String autor;
    private final String categoria;

    public Libro(String isbn, String titulo, String autor, String categoria) {
        if (isbn == null || isbn.isBlank() ||
            titulo == null || titulo.isBlank() ||
            autor == null || autor.isBlank() ||
            categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Ningún campo puede ser nulo o vacío");
        }
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
    }

    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getCategoria() { return categoria; }

    Override
    public String toString() {
        return String.format("[%s] %s - %s (%s)", isbn, titulo, autor, categoria);
    }
}


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Usuario {
    private final String id;
    private final String nombre;
    private final List<String> isbnsPrestados;

    public Usuario(String id, String nombre) {
        if (id == null || id.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Id y nombre no pueden ser nulos o vacíos");
        }
        this.id = id;
        this.nombre = nombre;
        this.isbnsPrestados = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public List<String> getIsbnsPrestados() {
        return Collections.unmodifiableList(isbnsPrestados);
    }

    // Métodos auxiliares
    public void prestar(String isbn) {
        isbnsPrestados.add(isbn);
    }

    public void devolver(String isbn) {
        isbnsPrestados.remove(isbn);
    }

    @Override
    public String toString() {
        return String.format("Usuario[%s - %s]", id, nombre);
    }
}


import java.util.*;

public class Biblioteca {
    private final Map<String, Libro> catalogoPorIsbn;
    private final Map<String, Usuario> usuariosPorId;
    private final Set<String> isbnsPrestados;

    public Biblioteca() {
        this.catalogoPorIsbn = new HashMap<>();
        this.usuariosPorId = new HashMap<>();
        this.isbnsPrestados = new HashSet<>();
    }

    // --- Gestión de libros ---
    public void añadirLibro(Libro libro) {
        catalogoPorIsbn.put(libro.getIsbn(), libro);
    }

    public void quitarLibro(String isbn) {
        if (isbnsPrestados.contains(isbn)) {
            System.out.println("No se puede quitar, el libro está prestado.");
            return;
        }
        catalogoPorIsbn.remove(isbn);
    }

    // --- Gestión de usuarios ---
    public void registrarUsuario(Usuario u) {
        usuariosPorId.put(u.getId(), u);
    }

    public void darBajaUsuario(String id) {
        Usuario u = usuariosPorId.get(id);
        if (u != null && u.getIsbnsPrestados().isEmpty()) {
            usuariosPorId.remove(id);
        } else {
            System.out.println("No se puede dar de baja, tiene libros prestados.");
        }
    }

    // --- Préstamos ---
    public void prestarLibro(String idUsuario, String isbn) {
        Usuario u = usuariosPorId.get(idUsuario);
        Libro l = catalogoPorIsbn.get(isbn);

        if (u == null || l == null) {
            System.out.println("Usuario o libro no encontrado.");
            return;
        }
        if (isbnsPrestados.contains(isbn)) {
            System.out.println("Libro ya prestado.");
            return;
        }

        u.prestar(isbn);
        isbnsPrestados.add(isbn);
    }

    public void devolverLibro(String idUsuario, String isbn) {
        Usuario u = usuariosPorId.get(idUsuario);
        if (u != null && u.getIsbnsPrestados().contains(isbn)) {
            u.devolver(isbn);
            isbnsPrestados.remove(isbn);
        } else {
            System.out.println("El usuario no tiene este libro prestado.");
        }
    }

    // --- Búsquedas ---
    public List<Libro> buscarPorTitulo(String texto) {
        return catalogoPorIsbn.values().stream()
                .filter(l -> l.getTitulo().toLowerCase().contains(texto.toLowerCase()))
                .toList();
    }

    public List<Libro> buscarPorAutor(String texto) {
        return catalogoPorIsbn.values().stream()
                .filter(l -> l.getAutor().toLowerCase().contains(texto.toLowerCase()))
                .toList();
    }

    public List<Libro> buscarPorCategoria(String texto) {
        return catalogoPorIsbn.values().stream()
                .filter(l -> l.getCategoria().toLowerCase().contains(texto.toLowerCase()))
                .toList();
    }

    // --- Listado ---
    public List<String> listarPrestados(String idUsuario) {
        Usuario u = usuariosPorId.get(idUsuario);
        if (u == null) return Collections.emptyList();
        return u.getIsbnsPrestados();
    }
}


public class Main {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();

        biblioteca.registrarUsuario(new Usuario("U1", "Ana"));
        biblioteca.registrarUsuario(new Usuario("U2", "Luis"));

        biblioteca.añadirLibro(new Libro("ISBN-001", "Clean Code", "Robert C. Martin", "Software"));
        biblioteca.añadirLibro(new Libro("ISBN-002", "Effective Java", "Joshua Bloch", "Java"));

        biblioteca.prestarLibro("U1", "ISBN-001");
        biblioteca.prestarLibro("U2", "ISBN-002");

        System.out.println("Libros prestados a Ana: " + biblioteca.listarPrestados("U1"));

        biblioteca.devolverLibro("U1", "ISBN-001");

        System.out.println("Buscar por autor 'Bloch': " + biblioteca.buscarPorAutor("Bloch"));
        System.out.println("Buscar por categoría 'Software': " + biblioteca.buscarPorCategoria("Software"));
    }
}


