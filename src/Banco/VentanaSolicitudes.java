/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Banco;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author Diego Esquivel
 */
public class VentanaSolicitudes extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaSolicitudes.class.getName());
    private JTable tablaSolicitudes;

    private DefaultTableModel modelo;
    private controlador.Usuario administradorActual;
    
    /**
     * Creates new form VentanaSolicitudes
     */
    
    public VentanaSolicitudes(controlador.Usuario administrador) {
    initComponents();

    if (administrador == null || !administrador.esAdmin()) {
        throw new IllegalArgumentException(
                "Se requiere un administrador válido.");
    }

    this.administradorActual = administrador;

    setTitle("Banco Defenders - Solicitudes de préstamos");
    setDefaultCloseOperation(
            javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

    crearInterfaz();
    cargarSolicitudes();
}
    
    private void crearInterfaz() {

    modelo = new DefaultTableModel(
            new Object[]{
                "ID Solicitud",
                "Fecha",
                "ID Cliente",
                "Nombre",
                "Monto",
                "Plazo",
                "Mensualidad",
                "Estado"
            }, 0) {

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    tablaSolicitudes = new JTable(modelo);

    tablaSolicitudes.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF);

    JScrollPane scroll = new JScrollPane(tablaSolicitudes);

   JButton btnActualizar = new JButton("Actualizar");
JButton btnAprobar = new JButton("Aprobar préstamo");
JButton btnRechazar = new JButton("Rechazar");
JButton btnCerrar = new JButton("Cerrar");

btnActualizar.addActionListener(e -> cargarSolicitudes());

btnAprobar.addActionListener(e -> aprobarSolicitud());

btnRechazar.addActionListener(e -> rechazarSolicitud());

btnCerrar.addActionListener(e -> dispose());

    JPanel panelBotones = new JPanel(
            new FlowLayout(FlowLayout.RIGHT));

   panelBotones.add(btnActualizar);
panelBotones.add(btnAprobar);
panelBotones.add(btnRechazar);
panelBotones.add(btnCerrar);

    getContentPane().removeAll();
    getContentPane().setLayout(new BorderLayout());

    getContentPane().add(scroll, BorderLayout.CENTER);
    getContentPane().add(panelBotones, BorderLayout.SOUTH);

    setSize(1000, 400);
    setLocationRelativeTo(null);
}
    
    private void cargarSolicitudes() {

    modelo.setRowCount(0);

    Path archivo = Path.of("solicitudes_prestamo.csv");

    if (!Files.exists(archivo)) {
        JOptionPane.showMessageDialog(this,
                "Todavía no existe el archivo de solicitudes.");
        return;
    }

    try {

        List<String> lineas = Files.readAllLines(
                archivo, StandardCharsets.UTF_8);

        for (int i = 1; i < lineas.size(); i++) {

            String[] datos = lineas.get(i).split(";", -1);

            if (datos.length < 10) {
                continue;
            }

            if (datos[9].equalsIgnoreCase("PENDIENTE")) {

                modelo.addRow(new Object[]{
                    datos[0],
                    datos[1],
                    datos[2],
                    datos[3],
                    datos[4],
                    datos[5] + " meses",
                    datos[6],
                    datos[9]
                });
            }
        }

    } catch (IOException e) {

        JOptionPane.showMessageDialog(this,
                "Error al cargar las solicitudes: "
                + e.getMessage());
    }
}

    // Rechaza la solicitud seleccionada.
private void rechazarSolicitud() {

    int fila = tablaSolicitudes.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(this,
                "Selecciona una solicitud.");
        return;
    }

    String idSolicitud = modelo.getValueAt(fila, 0).toString();

    int confirmacion = JOptionPane.showConfirmDialog(
            this,
            "¿Deseas rechazar esta solicitud?",
            "Confirmar rechazo",
            JOptionPane.YES_NO_OPTION
    );

    if (confirmacion != JOptionPane.YES_OPTION) {
        return;
    }

    try {

        boolean actualizado = SolicitudesPrestamo.actualizarEstado(
                idSolicitud, "RECHAZADA");

        if (actualizado) {
            JOptionPane.showMessageDialog(this,
                    "La solicitud fue rechazada.");
            cargarSolicitudes();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo rechazar la solicitud.");
        }

    } catch (IOException e) {
        JOptionPane.showMessageDialog(this,
                "Error al rechazar la solicitud: " + e.getMessage());
    }
}


// Aprueba y acredita el préstamo de la solicitud seleccionada.
private void aprobarSolicitud() {

    int fila = tablaSolicitudes.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(this,
                "Selecciona una solicitud.");
        return;
    }

    String idSolicitud =
            modelo.getValueAt(fila, 0).toString();

    String idCliente =
            modelo.getValueAt(fila, 2).toString();

    try {

        double monto = Double.parseDouble(
                modelo.getValueAt(fila, 4).toString());

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas aprobar el préstamo de $"
                + monto + " al cliente " + idCliente + "?",
                "Confirmar aprobación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        // 1. Registrar el préstamo.
        boolean registrado =
                RegistroPrestamos.registrarPrestamoDesdeSolicitud(
                        idSolicitud);

        if (!registrado) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo registrar el préstamo. "
                    + "Comprueba si ya existe.");
            return;
        }

        // 2. Iniciar la acreditación.
        boolean iniciado =
                RegistroPrestamos.iniciarAcreditacion(idSolicitud);

        if (!iniciado) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo iniciar la acreditación.");
            return;
        }

        // 3. Acreditar el dinero al cliente.
        boolean acreditado =
                controlador.acreditarPrestamo(
                        idCliente, monto, idSolicitud);

        if (!acreditado) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo acreditar el préstamo al cliente.");
            return;
        }

        // 4. Confirmar la acreditación.
        boolean confirmado =
                RegistroPrestamos.confirmarAcreditacion(idSolicitud);

        if (!confirmado) {
            JOptionPane.showMessageDialog(this,
                    "El dinero fue acreditado, pero no se pudo "
                    + "confirmar el registro del préstamo.");
            return;
        }

        // 5. Activar el préstamo.
        boolean activado =
                RegistroPrestamos.activarPrestamo(idSolicitud);

        if (!activado) {
            JOptionPane.showMessageDialog(this,
                    "El préstamo fue acreditado, pero no se pudo activar.");
            return;
        }

        // 6. Marcar la solicitud como aprobada.
        boolean actualizada =
                SolicitudesPrestamo.actualizarEstado(
                        idSolicitud, "APROBADA");

        if (!actualizada) {
            JOptionPane.showMessageDialog(this,
                    "El préstamo fue acreditado y activado, "
                    + "pero no se pudo actualizar la solicitud.");
            return;
        }

        JOptionPane.showMessageDialog(this,
                "¡Préstamo aprobado y acreditado correctamente!");

        cargarSolicitudes();

    } catch (IOException | NumberFormatException e) {

        JOptionPane.showMessageDialog(this,
                "Error al aprobar el préstamo: " + e.getMessage());
    }
}

   
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
