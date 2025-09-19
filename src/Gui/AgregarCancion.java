package Gui;

import logica.Cancion;
import logica.Lista;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.Bitstream;
import java.io.File;
import java.io.FileInputStream;
import java.io.BufferedInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.swing.*;
import java.awt.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.util.concurrent.TimeUnit;

public class AgregarCancion extends JFrame {
    private Lista listaReproduccion;
    private JFrame menuPrincipalFrame;

    private JTextField nombreField;
    private JTextField artistaField;
    private JTextField generoField;
    private JTextField imagenField;
    private JTextField archivoMusicaField;

    public AgregarCancion(Lista listaReproduccion, JFrame menuPrincipalFrame) {
        this.listaReproduccion = listaReproduccion;
        this.menuPrincipalFrame = menuPrincipalFrame;

        setTitle("Agregar Nueva Cancion");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                menuPrincipalFrame.setVisible(true);
            }
        });

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Ingresa los detalles de la cancion");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 1; gbc.gridx = 0; formPanel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; nombreField = new JTextField(20); formPanel.add(nombreField, gbc);

        gbc.gridy = 2; gbc.gridx = 0; formPanel.add(new JLabel("Artista:"), gbc);
        gbc.gridx = 1; artistaField = new JTextField(20); formPanel.add(artistaField, gbc);

        gbc.gridy = 3; gbc.gridx = 0; formPanel.add(new JLabel("Genero:"), gbc);
        gbc.gridx = 1; generoField = new JTextField(20); formPanel.add(generoField, gbc);

        gbc.gridy = 4; gbc.gridx = 0; formPanel.add(new JLabel("Imagen:"), gbc);
        gbc.gridx = 1;
        JPanel imageFilePanel = new JPanel(new BorderLayout(5, 0));
        imagenField = new JTextField(15);
        imagenField.setEditable(false);
        JButton browseImageButton = new JButton("Buscar...");
        browseImageButton.addActionListener(e -> seleccionarArchivoImagen());
        imageFilePanel.add(imagenField, BorderLayout.CENTER);
        imageFilePanel.add(browseImageButton, BorderLayout.EAST);
        formPanel.add(imageFilePanel, gbc);

        gbc.gridy = 5; gbc.gridx = 0; formPanel.add(new JLabel("Musica:"), gbc);
        gbc.gridx = 1;
        JPanel musicFilePanel = new JPanel(new BorderLayout(5, 0));
        archivoMusicaField = new JTextField(15);
        archivoMusicaField.setEditable(false);
        JButton browseMusicButton = new JButton("Buscar...");
        browseMusicButton.addActionListener(e -> seleccionarArchivoMusica());
        musicFilePanel.add(archivoMusicaField, BorderLayout.CENTER);
        musicFilePanel.add(browseMusicButton, BorderLayout.EAST);
        formPanel.add(musicFilePanel, gbc);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Guardar Cancion");
        saveButton.addActionListener(e -> guardarCancion());
        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(e -> {
            dispose();
            menuPrincipalFrame.setVisible(true);
        });
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void seleccionarArchivoMusica() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos de Musica MP3", "mp3"));
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            archivoMusicaField.setText(selectedFile.getAbsolutePath());
        }
    }

    private void seleccionarArchivoImagen() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos de Imagen (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            imagenField.setText(selectedFile.getAbsolutePath());
        }
    }

    private void guardarCancion() {
        String nombre = nombreField.getText().trim();
        String artista = artistaField.getText().trim();
        String genero = generoField.getText().trim();
        String imagen = imagenField.getText().trim();
        String archivoMusica = archivoMusicaField.getText().trim();

        if (nombre.isEmpty() || artista.isEmpty() || archivoMusica.isEmpty()) {
            return;
        }

        String duracion = obtenerDuracion(archivoMusica);
        if (duracion == null) {
            return;
        }

        Cancion nuevaCancion = new Cancion(nombre, artista, duracion, genero, archivoMusica, imagen);
        listaReproduccion.agregarCancion(nuevaCancion);

        dispose();
        menuPrincipalFrame.setVisible(true);
    }

    private String obtenerDuracion(String filePath) {
        try (FileInputStream fis = new FileInputStream(new File(filePath));
             BufferedInputStream bis = new BufferedInputStream(fis)) {

            Bitstream bitstream = new Bitstream(bis);
            Header header = bitstream.readFrame();

            if (header != null) {
                int totalFrames = 0;
                long totalBytes = new File(filePath).length();
                double frameSize = (header.ms_per_frame() * header.bitrate() / 8.0) / 1000.0;
                if (frameSize > 0) {
                    totalFrames = (int) (totalBytes / frameSize);
                }

                long totalMilliseconds = (long) (header.ms_per_frame() * totalFrames);
                long minutes = TimeUnit.MILLISECONDS.toMinutes(totalMilliseconds);
                long seconds = TimeUnit.MILLISECONDS.toSeconds(totalMilliseconds) - TimeUnit.MINUTES.toSeconds(minutes);
                return String.format("%02d:%02d", minutes, seconds);
            }
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
        } catch (Exception e) {
        }
        return null;
    }
}