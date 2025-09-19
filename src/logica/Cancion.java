package logica;


public class Cancion {
    private String nombre;
    private String artista;
    private String duracion;
    private String imagen;
    private String genero;

    public Cancion(String nombre, String artista, String duracion, String imagen, String genero) {
        this.nombre = nombre;
        this.artista = artista;
        this.duracion = duracion;
        this.imagen = imagen;
        this.genero = genero;
    }

    public String getNombre() {
        return nombre;
    }

    public String getArtista() {
        return artista;
    }

    public String getDuracion() {
        return duracion;
    }

    public String getImagen() {
        return imagen;
    }

    public String getGenero() {
        return genero;
    }

    @Override
    public String toString() {
        return nombre + " - " + artista;
    }
}
