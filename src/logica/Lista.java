package logica;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class Lista {
    private Nodo head;
    private static final String FILE_NAME = "playlist.bin";

    private static final int NOMBRE_SIZE = 100;
    private static final int ARTISTA_SIZE = 100;
    private static final int DURACION_SIZE = 20;
    private static final int GENERO_SIZE = 50;
    private static final int ARCHIVO_MUSICA_SIZE = 400;
    private static final int IMAGEN_SIZE = 400;
private static final int RECORD_SIZE = NOMBRE_SIZE + ARTISTA_SIZE + DURACION_SIZE + GENERO_SIZE + ARCHIVO_MUSICA_SIZE + IMAGEN_SIZE;

    public Lista() {
        this.head = null;
        cargarCanciones();
    }

    public void agregarCancion(Cancion nuevaCancion) {
        Nodo nuevoNodo = new Nodo(nuevaCancion);
        if (head == null) {
            head = nuevoNodo;
        } else {
            Nodo temp = head;
            while (temp.siguiente != null) {
                temp = temp.siguiente;
            }
            temp.siguiente = nuevoNodo;
        }
        guardarCanciones();
    }

    public List<Cancion> leerCanciones() {
        List<Cancion> canciones = new ArrayList<>();
        Nodo temp = head;
        while (temp != null) {
            canciones.add(temp.cancion);
            temp = temp.siguiente;
        }
        return canciones;
    }

    public boolean eliminarCancion(String nombreCompleto) {
        String[] partes = nombreCompleto.split(" - ");
        if (partes.length < 2) return false;
        String nombre = partes[0].trim();

        if (head == null) {
            return false;
        }

        if (head.cancion.getNombre().equals(nombre)) {
            head = head.siguiente;
            guardarCanciones();
            return true;
        }

        Nodo current = head;
        while (current.siguiente != null && !current.siguiente.cancion.getNombre().equals(nombre)) {
            current = current.siguiente;
        }

        if (current.siguiente != null) {
            current.siguiente = current.siguiente.siguiente;
            guardarCanciones();
            return true;
        }

        return false;
    }

    private void guardarCanciones() {
        try (RandomAccessFile raf = new RandomAccessFile(FILE_NAME, "rw")) {
            raf.setLength(0);

            Nodo current = head;
            while (current != null) {
                escribirString(raf, current.cancion.getNombre(), NOMBRE_SIZE);
                escribirString(raf, current.cancion.getArtista(), ARTISTA_SIZE);
                escribirString(raf, current.cancion.getDuracion(), DURACION_SIZE);
                escribirString(raf, current.cancion.getGenero(), GENERO_SIZE);
                escribirString(raf, current.cancion.getArchivoMusica(), ARCHIVO_MUSICA_SIZE);
                escribirString(raf, current.cancion.getImagen(), IMAGEN_SIZE);

                current = current.siguiente;
            }
        } catch (IOException e) {
        }
    }

    private void cargarCanciones() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }

        head = null;
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long numRecords = raf.length() / RECORD_SIZE;
            for (int i = 0; i < numRecords; i++) {
                raf.seek(i * RECORD_SIZE);
                String nombre = leerString(raf, NOMBRE_SIZE);
                String artista = leerString(raf, ARTISTA_SIZE);
                String duracion = leerString(raf, DURACION_SIZE);
                String genero = leerString(raf, GENERO_SIZE);
                String archivoMusica = leerString(raf, ARCHIVO_MUSICA_SIZE);
                String imagen = leerString(raf, IMAGEN_SIZE);

                Cancion nuevaCancion = new Cancion(nombre, artista, duracion, genero, archivoMusica, imagen);
                agregarSinGuardar(nuevaCancion);
            }
        } catch (IOException e) {
        }
    }

    private void agregarSinGuardar(Cancion nuevaCancion) {
        Nodo nuevoNodo = new Nodo(nuevaCancion);
        if (head == null) {
            head = nuevoNodo;
        } else {
            Nodo temp = head;
            while (temp.siguiente != null) {
                temp = temp.siguiente;
            }
            temp.siguiente = nuevoNodo;
        }
    }

    private void escribirString(RandomAccessFile raf, String s, int size) throws IOException {
        byte[] buffer = new byte[size];
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        System.arraycopy(bytes, 0, buffer, 0, Math.min(bytes.length, size));
        raf.write(buffer);
    }

    private String leerString(RandomAccessFile raf, int size) throws IOException {
        byte[] buffer = new byte[size];
        raf.readFully(buffer);
        int actualSize = 0;
        while (actualSize < size && buffer[actualSize] != 0) {
            actualSize++;
        }
        return new String(buffer, 0, actualSize, StandardCharsets.UTF_8).trim();
    }

    public void cerrar() {
    }
}