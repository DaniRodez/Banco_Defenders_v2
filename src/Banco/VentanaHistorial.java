package Banco;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

//Ventana que muestra el historial de movimientos de un usuario
//Se abre encima de la ventana que la llama (el menu del usuario o el panel del admin)
public class VentanaHistorial extends JDialog {

    public VentanaHistorial(Window padre, String idUsuario, String nombreCompleto) {
        super(padre, "Historial de " + nombreCompleto, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        List<HistorialMovimientos.Movimiento> movimientos = HistorialMovimientos.obtener(idUsuario);

        JLabel titulo = new JLabel("Historial de " + nombreCompleto + "  (" + idUsuario + ")");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(evt -> dispose());
        JPanel pie = new JPanel();
        pie.add(cerrar);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(titulo, BorderLayout.NORTH);
        getContentPane().add(crearContenido(movimientos), BorderLayout.CENTER);
        getContentPane().add(pie, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(520, 320));
        pack();
        setLocationRelativeTo(padre);
    }

    //Tabla con los movimientos, o un aviso si todavia no hay ninguno
    private java.awt.Component crearContenido(List<HistorialMovimientos.Movimiento> movimientos) {
        if (movimientos.isEmpty()) {
            JLabel vacio = new JLabel("Este usuario todavia no tiene movimientos.", SwingConstants.CENTER);
            vacio.setPreferredSize(new Dimension(520, 200));
            return vacio;
        }

        String[] columnas = {"Fecha", "Movimiento", "Monto", "Saldo"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        
for (HistorialMovimientos.Movimiento m : movimientos) {

    String movimiento;
    String signo;

    switch (m.tipo.toUpperCase()) {

        case "RETIRO":
            movimiento = "Retiro";
            signo = "-";
            break;

        case "PRESTAMO":
            movimiento = "Préstamo";
            signo = "+";
            break;

        case "PAGO_PRESTAMO":
            movimiento = "Pago de préstamo";
            signo = "-";
            break;

        case "DEPOSITO":
            movimiento = "Depósito";
            signo = "+";
            break;

        default:
            movimiento = m.tipo;
            signo = "";
            break;
    }

    modelo.addRow(new Object[]{
        m.fecha,
        movimiento,
        signo + "$" + String.format(Locale.US, "%,.2f", m.monto),
        "$" + String.format(Locale.US, "%,.2f", m.saldo)
    });
}


        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);

        //montos y saldos alineados a la derecha
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        tabla.getColumnModel().getColumn(2).setCellRenderer(derecha);
        tabla.getColumnModel().getColumn(3).setCellRenderer(derecha);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(170);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        scroll.setPreferredSize(new Dimension(560, 280));
        return scroll;
    }
}
