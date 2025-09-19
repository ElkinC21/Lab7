package Gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import logica.Cancion;
import logica.Lista;

public class MenuPrincipal {

    private JFrame frame;
    private Lista listaReproduccion;

    public MenuPrincipal() {
        frame = new JFrame("Reproductor de Musica");
        frame.setSize(450, 350);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(20, 20));
        frame.setLocationRelativeTo(null);

        listaReproduccion = new Lista();

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(230, 230, 230));
        JLabel titleLabel = new JLabel("Reproductor de Musica");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(50, 50, 50));
        titlePanel.add(titleLabel);
        frame.add(titlePanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));

        Font buttonFont = new Font("Arial", Font.PLAIN, 16);
        Color buttonColor = new Color(70, 70, 70);

        JButton btnAbrirReproductor = new JButton("Abrir Reproductor");
        btnAbrirReproductor.setFont(buttonFont);
        btnAbrirReproductor.setBackground(buttonColor);
        btnAbrirReproductor.setForeground(Color.WHITE);
        btnAbrirReproductor.setFocusPainted(false);
        btnAbrirReproductor.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.add(btnAbrirReproductor);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnAgregarMusica = new JButton("Agregar Musica");
        btnAgregarMusica.setFont(buttonFont);
        btnAgregarMusica.setBackground(buttonColor);
        btnAgregarMusica.setForeground(Color.WHITE);
        btnAgregarMusica.setFocusPainted(false);
        btnAgregarMusica.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.add(btnAgregarMusica);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnEliminarMusica = new JButton("Eliminar Musica");
        btnEliminarMusica.setFont(buttonFont);
        btnEliminarMusica.setBackground(buttonColor);
        btnEliminarMusica.setForeground(Color.WHITE);
        btnEliminarMusica.setFocusPainted(false);
        btnEliminarMusica.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.add(btnEliminarMusica);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnSalir = new JButton("Salir");
        btnSalir.setFont(buttonFont);
        btnSalir.setBackground(buttonColor);
        btnSalir.setForeground(Color.WHITE);
        btnSalir.setFocusPainted(false);
        btnSalir.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.add(btnSalir);

        frame.add(buttonPanel, BorderLayout.CENTER);

        btnAbrirReproductor.addActionListener(e -> {
            new Reproductor(listaReproduccion, frame);
            frame.setVisible(false);
        });

        btnAgregarMusica.addActionListener(e -> {
            new AgregarCancion(listaReproduccion, frame);
            frame.setVisible(false);
        });

        btnEliminarMusica.addActionListener(e -> eliminarCancion());

        btnSalir.addActionListener(e -> {
            listaReproduccion.cerrar();
            System.exit(0);
        });

        frame.setVisible(true);
    }

    private void eliminarCancion() {
        List<Cancion> canciones = listaReproduccion.leerCanciones();
        if (canciones.isEmpty()) {
            return;
        }

        String[] nombresCanciones = new String[canciones.size()];
        for (int i = 0; i < canciones.size(); i++) {
            nombresCanciones[i] = canciones.get(i).getNombre() + " - " + canciones.get(i).getArtista();
        }

        String cancionSeleccionada = (String) JOptionPane.showInputDialog(
                frame,
                "Selecciona la cancion a eliminar:",
                "Eliminar Musica",
                JOptionPane.PLAIN_MESSAGE,
                null,
                nombresCanciones,
                nombresCanciones[0]
        );

        if (cancionSeleccionada != null) {
            listaReproduccion.eliminarCancion(cancionSeleccionada);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MenuPrincipal());
    }
}