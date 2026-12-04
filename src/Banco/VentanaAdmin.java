package Banco;

import javax.swing.JOptionPane;

//Ventana que contiene el panel Admin
//Solo deja entrar si el usuario que inicio sesion es administrador
public class VentanaAdmin extends javax.swing.JFrame {

    public VentanaAdmin(controlador.Usuario usuario) {
        setTitle("Banco Defenders - Administrador");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        if (usuario == null || !usuario.esAdmin()) {
            //No es admin: no se carga ningun dato y se regresa al inicio de sesion
            JOptionPane.showMessageDialog(null, "No tienes permiso para entrar a este panel.",
                    "Acceso denegado", JOptionPane.ERROR_MESSAGE);
            java.awt.EventQueue.invokeLater(() -> {
                new Registro().setVisible(true);
                dispose();
            });
            return;
        }

        getContentPane().add(new Admin(usuario));
        pack();
        setLocationRelativeTo(null);
    }
}
