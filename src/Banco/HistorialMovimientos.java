package Banco;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

//Guarda y consulta el historial de movimientos (depositos y retiros) de cada usuario
//Cada movimiento es una linea del archivo: fecha;idUsuario;tipo;monto;saldo
public class HistorialMovimientos {

    //archivo donde se guardan todos los movimientos
    private static final String ARCHIVO_HISTORIAL = "historial.csv";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    //Datos de un movimiento ya guardado
    public static class Movimiento {
        public final String fecha;
        public final String idUsuario;
        public final String tipo;
        public final double monto;
        public final double saldo;
        public final String idSolicitud;
        

        public Movimiento(String fecha, String idUsuario, String tipo,
        double monto, double saldo, String idSolicitud) {
    this.fecha = fecha;
    this.idUsuario = idUsuario;
    this.tipo = tipo;
    this.monto = monto;
    this.saldo = saldo;
    this.idSolicitud = idSolicitud;
}
        // Constructor compatible con movimientos antiguos.
public Movimiento(String fecha, String idUsuario, String tipo,
        double monto, double saldo) {
    this(fecha, idUsuario, tipo, monto, saldo, null);
}
    }
    
    

    //Agrega un movimiento al final del archivo
    //Se llama despues de actualizar el saldo, asi que guarda el saldo que quedo
    public static void registrar(controlador.Usuario usuario, String tipo, double monto) {
        if (usuario == null) {
            return;
        }
        String linea = LocalDateTime.now().format(FORMATO_FECHA) + ";"
                + usuario.id + ";"
                + tipo + ";"
                + String.format(Locale.ROOT, "%.2f", monto) + ";"
                + String.format(Locale.ROOT, "%.2f", usuario.sueldo);

        //true = agregar al final sin borrar lo anterior
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARCHIVO_HISTORIAL, true), StandardCharsets.UTF_8))) {
            bw.write(linea);
            bw.newLine();
        } catch (IOException ex) {
            System.err.println("Hubo un error al guardar el historial " + ex.getMessage());
        }
    }
    
    // Registra un préstamo y lo relaciona con su solicitud.
public static boolean registrarPrestamo(
        controlador.Usuario usuario,
        String idSolicitud,
        double monto) throws IOException {
       // Validar datos del Prestamo
    if (usuario == null || idSolicitud == null
            || idSolicitud.isBlank() || monto <= 0
            || !Double.isFinite(monto)) {
        throw new IllegalArgumentException(
                "Los datos del préstamo no son válidos.");
    }
    // Verificar que la solicitud no tenga ya un préstamo registrado
    if (existePrestamoSolicitud(idSolicitud)) {
        return false;
    }

    String linea = LocalDateTime.now().format(FORMATO_FECHA) + ";"
            + usuario.id + ";"
            + "PRESTAMO" + ";"
            + String.format(Locale.ROOT, "%.2f", monto) + ";"
            + String.format(Locale.ROOT, "%.2f", usuario.sueldo) + ";"
            + idSolicitud;

    try (BufferedWriter bw = new BufferedWriter(
            new OutputStreamWriter(
                    new FileOutputStream(ARCHIVO_HISTORIAL, true),
                    StandardCharsets.UTF_8))) {

        bw.write(linea);
        bw.newLine();
    }

    return true;
}

// Registra el pago de una mensualidad de un préstamo.
public static boolean registrarPagoPrestamo(
        controlador.Usuario usuario,
        String idPrestamo,
        double monto) throws IOException {

    if (usuario == null || idPrestamo == null
            || idPrestamo.isBlank()
            || monto <= 0 || !Double.isFinite(monto)) {

        return false;
    }

    String linea = LocalDateTime.now().format(FORMATO_FECHA) + ";"
            + usuario.id + ";"
            + "PAGO_PRESTAMO" + ";"
            + String.format(Locale.ROOT, "%.2f", monto) + ";"
            + String.format(Locale.ROOT, "%.2f", usuario.sueldo) + ";"
            + idPrestamo;

    try (BufferedWriter bw = new BufferedWriter(
            new OutputStreamWriter(
                    new FileOutputStream(ARCHIVO_HISTORIAL, true),
                    StandardCharsets.UTF_8))) {

        bw.write(linea);
        bw.newLine();
    }

    return true;
}

// Comprueba si una solicitud ya tiene registrado un préstamo.
public static boolean existePrestamoSolicitud(
        String idSolicitud) throws IOException {

    if (idSolicitud == null || idSolicitud.isBlank()) {
        return false;
    }

    File archivo = new File(ARCHIVO_HISTORIAL);

    if (!archivo.exists()) {
        return false;
    }

    try (BufferedReader br = new BufferedReader(
            new InputStreamReader(
                    new FileInputStream(archivo),
                    StandardCharsets.UTF_8))) {

        String linea;

        while ((linea = br.readLine()) != null) {

            String[] partes = linea.split(";", -1);

            if (partes.length == 6
                    && partes[2].trim().equalsIgnoreCase("PRESTAMO")
                    && partes[5].trim().equals(idSolicitud)) {

                return true;
            }
        }
    }

    return false;
}

    
// Regresa los movimientos de un usuario, del mas reciente al mas antiguo
public static List<Movimiento> obtener(String idUsuario) {
    List<Movimiento> lista = new ArrayList<>();
    File archivo = new File(ARCHIVO_HISTORIAL);

    if (!archivo.exists() || idUsuario == null) {
        return lista;
    }

    try (BufferedReader br = new BufferedReader(
            new InputStreamReader(
                    new FileInputStream(archivo),
                    StandardCharsets.UTF_8))) {

        String linea;

        while ((linea = br.readLine()) != null) {

            if (linea.trim().isEmpty()) {
                continue;
            }

            String[] partes = linea.split(";", -1);

            // Acepta movimientos antiguos de 5 columnas
            // y movimientos de préstamo de 6 columnas.
            if ((partes.length != 5 && partes.length != 6)
                    || !partes[1].trim().equalsIgnoreCase(idUsuario)) {
                continue;
            }

            try {
                String idSolicitud = partes.length == 6
                        ? partes[5].trim()
                        : null;

                lista.add(new Movimiento(
                        partes[0].trim(),
                        partes[1].trim(),
                        partes[2].trim(),
                        Double.parseDouble(partes[3].trim()),
                        Double.parseDouble(partes[4].trim()),
                        idSolicitud
                ));

            } catch (NumberFormatException ignored) {
                // Si una linea esta dañada, se omite.
            }
        }

    } catch (IOException ex) {
        System.err.println(
                "Error al cargar el historial: " + ex.getMessage());
    }

    java.util.Collections.reverse(lista);
    return lista;
}

}
