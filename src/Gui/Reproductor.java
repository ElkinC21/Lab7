package Gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.List;
import logica.Cancion;
import logica.Lista;
import logica.RMusica;
import java.util.concurrent.TimeUnit;
import java.util.Timer;
import java.util.TimerTask;

public class Reproductor extends JFrame {
    private JList<String> listaCanciones;
    private DefaultListModel<String> model;
    private Lista listaReproduccion;
    private JLabel imagenLabel;
    private JLabel cancionLabel;
    private JLabel autorLabel;
    private JLabel generoLabel;
    private Cancion cancionReproduciendo;
    private RMusica reproductor;
    private JFrame menuPrincipalFrame;
    private JButton btnReproducirPausarReanudar;
    private JProgressBar progressBar;
    private JLabel duracionLabel;
    private Timer timer;

    public Reproductor(Lista listaReproduccion, JFrame menuPrincipalFrame) {
        this.listaReproduccion = listaReproduccion;
        this.menuPrincipalFrame = menuPrincipalFrame;

        setTitle("Reproductor de Musica");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                detener();
                dispose();
            }
        });

        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout(15, 15));
        
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        imagenLabel = new JLabel();
        imagenLabel.setPreferredSize(new Dimension(250, 250));
        imagenLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        imagenLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(3, 1, 0, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        infoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cancionLabel = new JLabel("Cancion: ");
        autorLabel = new JLabel("Autor: ");
        generoLabel = new JLabel("Genero: ");

        Font infoFont = new Font("Arial", Font.BOLD, 14);
        cancionLabel.setFont(infoFont);
        autorLabel.setFont(infoFont);
        generoLabel.setFont(infoFont);

        infoPanel.add(cancionLabel);
        infoPanel.add(autorLabel);
        infoPanel.add(generoLabel);
        
        JPanel progressPanel = new JPanel(new BorderLayout(5, 0));
        progressBar = new JProgressBar();
        duracionLabel = new JLabel("00:00 / 00:00");
        
        progressPanel.add(progressBar, BorderLayout.CENTER);
        progressPanel.add(duracionLabel, BorderLayout.EAST);
        progressPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(imagenLabel);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(infoPanel);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(progressPanel);

        add(topPanel, BorderLayout.NORTH);

        model = new DefaultListModel<>();
        actualizarListaCanciones();
        listaCanciones = new JList<>(model);
        listaCanciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCanciones.setFont(new Font("Arial", Font.PLAIN, 14));
        
        listaCanciones.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarCancion();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(listaCanciones);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY), "Playlist",
            0, 0, new Font("Arial", Font.BOLD, 12), Color.DARK_GRAY));
        add(scrollPane, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        btnReproducirPausarReanudar = new JButton("▶️ Play");
        JButton btnReiniciar = new JButton("🔄 Stop");
        JButton btnAtras = new JButton("⬅️ Atras");

        Font buttonFont = new Font("Arial", Font.BOLD, 12);
        btnReproducirPausarReanudar.setFont(buttonFont);
        btnReiniciar.setFont(buttonFont);
        btnAtras.setFont(buttonFont);

        panelBotones.add(btnReproducirPausarReanudar);
        panelBotones.add(btnReiniciar);
        panelBotones.add(btnAtras);
        
        add(panelBotones, BorderLayout.SOUTH);

        reproductor = new RMusica();

        btnReproducirPausarReanudar.addActionListener(e -> manejarReproducirPausarReanudar());
        btnReiniciar.addActionListener(e -> reiniciar());
        
        btnAtras.addActionListener(e -> {
            detener();
            menuPrincipalFrame.setVisible(true);
            dispose();
        });

        setVisible(true);
    }

    private void manejarReproducirPausarReanudar() {
        if (reproductor.estaPausado()) {
            reproductor.reanudar();
            btnReproducirPausarReanudar.setText("⏸️ Pause");
            iniciarTemporizador();
        } else if (reproductor.estaReproduciendo()) {
            reproductor.pausar();
            btnReproducirPausarReanudar.setText("▶️ Play");
            detenerTemporizador();
        } else {
            reproducir();
            btnReproducirPausarReanudar.setText("⏸️ Pause");
            iniciarTemporizador();
        }
    }

    private void reiniciar() {
        if (cancionReproduciendo != null) {
            reproductor.reiniciar();
            btnReproducirPausarReanudar.setText("⏸️ Pause");
            reiniciarBarraProgreso();
            iniciarTemporizador();
        }
    }

    private void reproducir() {
        if (cancionReproduciendo != null) {
            reproductor.reproducir(cancionReproduciendo.getArchivoMusica());
        }
    }

    private void detener() {
        reproductor.detener();
        btnReproducirPausarReanudar.setText("▶️ Play");
        detenerTemporizador();
        progressBar.setValue(0);
        duracionLabel.setText("00:00 / 00:00");
    }

    private void actualizarListaCanciones() {
        model.clear();
        listaReproduccion.leerCanciones().forEach(cancion -> {
            model.addElement(cancion.getNombre() + " - " + cancion.getArtista());
        });
    }

    private void seleccionarCancion() {
        int selectedIndex = listaCanciones.getSelectedIndex();
        if (selectedIndex != -1) {
            List<Cancion> canciones = listaReproduccion.leerCanciones();
            cancionReproduciendo = canciones.get(selectedIndex);
            
            cancionLabel.setText("Cancion: " + cancionReproduciendo.getNombre());
            autorLabel.setText("Autor: " + cancionReproduciendo.getArtista());
            generoLabel.setText("Genero: " + cancionReproduciendo.getGenero());

            mostrarImagen(cancionReproduciendo.getImagen());
            
            if (reproductor.estaReproduciendo() || reproductor.estaPausado()) {
                detener();
            }
            
            reiniciarBarraProgreso();
        }
    }

    private void mostrarImagen(String imagenPath) {
        imagenLabel.setText(null);
        imagenLabel.setIcon(null);

        if (imagenPath == null || imagenPath.isEmpty()) {
            imagenLabel.setText("No hay imagen");
            return;
        }

        try {
            File imageFile = new File(imagenPath);
            if (!imageFile.exists()) {
                throw new Exception("File not found");
            }

            ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
            Image image = icon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
            imagenLabel.setIcon(new ImageIcon(image));

        } catch (Exception e) {
            imagenLabel.setText("No hay imagen");
        }
    }

    private void reiniciarBarraProgreso() {
        if (cancionReproduciendo != null) {
            String duracionStr = cancionReproduciendo.getDuracion();
            if (duracionStr != null && duracionStr.contains(":")) {
                try {
                    String[] parts = duracionStr.split(":");
                    int minutes = Integer.parseInt(parts[0]);
                    int seconds = Integer.parseInt(parts[1]);
                    int totalSeconds = minutes * 60 + seconds;
                    progressBar.setMaximum(totalSeconds);
                    progressBar.setValue(0);
                    duracionLabel.setText("00:00 / " + duracionStr);
                } catch (NumberFormatException e) {
                    progressBar.setMaximum(100);
                    progressBar.setValue(0);
                    duracionLabel.setText("Duracion invalida");
                }
            } else {
                progressBar.setMaximum(100);
                progressBar.setValue(0);
                duracionLabel.setText("Duracion no disponible");
            }
        } else {
            progressBar.setMaximum(100);
            progressBar.setValue(0);
            duracionLabel.setText("Selecciona una cancion");
        }
    }

   private void iniciarTemporizador() {
    detenerTemporizador();
    timer = new Timer();
    timer.scheduleAtFixedRate(new TimerTask() {
        @Override
        public void run() {
            if (reproductor.estaReproduciendo()) {
                long elapsedSeconds = reproductor.obtenerTiempoActualEnSegundos();
                
               
                int totalSeconds = progressBar.getMaximum();
                if (elapsedSeconds >= totalSeconds) {
                    progressBar.setValue(totalSeconds);
                    String totalDuration = formatearTiempo(totalSeconds);
                    duracionLabel.setText(totalDuration + " / " + totalDuration);
                    detener(); 
                    return; 
                }

                progressBar.setValue((int) elapsedSeconds);
                String currentDuration = formatearTiempo((int) elapsedSeconds);
                duracionLabel.setText(currentDuration + " / " + cancionReproduciendo.getDuracion());
            } else if (!reproductor.estaPausado()) {
               
                detener();
            }
        }
    }, 1000, 1000);
}

    private void detenerTemporizador() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private String formatearTiempo(int totalSeconds) {
        long minutes = TimeUnit.SECONDS.toMinutes(totalSeconds);
        long seconds = totalSeconds - TimeUnit.MINUTES.toSeconds(minutes);
        return String.format("%02d:%02d", minutes, seconds);
    }
}