package logica;

public class Cancion {

    private String nombre;
    private String artista;
    private String duracion;
    private String genero;
    private String Musica;
    private String imagen;

    public Cancion(String nombre, String artista, String duracion, String genero, String Musica, String imagen) {
        this.nombre = nombre;
        this.artista = artista;
        this.duracion = duracion;
        this.genero = genero;
        this.Musica = Musica;
        this.imagen = imagen;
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

    public String getGenero() {
        return genero;
    }

    public String getArchivoMusica() {
        return Musica;
    }

    public String getImagen() {
        return imagen;
    }
}