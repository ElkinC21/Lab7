package logica;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import javazoom.jl.player.Player;
import java.io.File;

public class RMusica {
    private Player player;
    private FileInputStream fis;
    private BufferedInputStream bis;
    private boolean estaPausado = false;
    private long ubicacionPausa;
    private long longitudCancion;
    private Thread ThreadReproductor;
    private String rutaArchivoActual;
    private long tiempoInicioReproduccion;

    public void reproducir(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.isEmpty() || !new File(rutaArchivo).exists()) {
            return;
        }

        try {
            detener();
            rutaArchivoActual = rutaArchivo;
            File musicFile = new File(rutaArchivo);
            fis = new FileInputStream(musicFile);
            bis = new BufferedInputStream(fis);
            player = new Player(bis);
            longitudCancion = musicFile.length();
            estaPausado = false;
            tiempoInicioReproduccion = System.currentTimeMillis();

            ThreadReproductor = new Thread(() -> {
                try {
                    player.play();
                } catch (Exception e) {
                }
            });
            ThreadReproductor.start();
        } catch (Exception e) {
        }
    }

    public void pausar() {
        if (player != null && !estaPausado) {
            try {
                ubicacionPausa = System.currentTimeMillis() - tiempoInicioReproduccion;
                player.close();
                estaPausado = true;
            } catch (Exception e) {
            }
        }
    }

    public void reanudar() {
        if (estaPausado && rutaArchivoActual != null) {
            try {
                fis = new FileInputStream(rutaArchivoActual);
                bis = new BufferedInputStream(fis);
                player = new Player(bis);
                fis.skip(longitudCancion - ubicacionPausa);
                tiempoInicioReproduccion = System.currentTimeMillis() - ubicacionPausa;

                ThreadReproductor = new Thread(() -> {
                    try {
                        player.play();
                    } catch (Exception e) {
                    }
                });
                ThreadReproductor.start();
                estaPausado = false;
            } catch (Exception e) {
            }
        }
    }

    public void detener() {
        if (player != null) {
            player.close();
        }
        estaPausado = false;
        ubicacionPausa = 0;
        tiempoInicioReproduccion = 0; // Se agregó esta línea
        player = null;
    }

    public void reiniciar() {
        if (rutaArchivoActual != null) {
            detener();
            reproducir(rutaArchivoActual);
        }
    }

    public long obtenerTiempoActualEnSegundos() {
        if (estaReproduciendo()) {
            return (System.currentTimeMillis() - tiempoInicioReproduccion) / 1000;
        } else if (estaPausado()) {
            return ubicacionPausa / 1000;
        }
        return 0;
    }

    public boolean estaReproduciendo() {
        return player != null && !estaPausado;
    }

    public boolean estaPausado() {
        return estaPausado;
    }
}