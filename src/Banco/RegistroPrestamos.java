/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Banco;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class RegistroPrestamos {

    private static final Path ARCHIVO =
            Path.of("prestamos.csv");

    private static final Path TEMPORAL =
            Path.of("prestamos_temp.csv");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String ENCABEZADO =
            "ID_PRESTAMO;ID_SOLICITUD;ID_CLIENTE;"
            + "FECHA_AUTORIZACION;MONTO_INICIAL;PLAZO;"
            + "MENSUALIDAD;SALDO_PENDIENTE;"
            + "CUOTAS_PAGADAS;ESTADO";
    
    // Representa los datos de un préstamo registrado.
public static class Prestamo {

    public String idPrestamo;
    public BigDecimal montoInicial;
    public BigDecimal mensualidad;
    public BigDecimal saldoPendiente;
    public int cuotasPagadas;

    public Prestamo(
            String idPrestamo,
            BigDecimal montoInicial,
            BigDecimal mensualidad,
            BigDecimal saldoPendiente,
            int cuotasPagadas) {

        this.idPrestamo = idPrestamo;
        this.montoInicial = montoInicial;
        this.mensualidad = mensualidad;
        this.saldoPendiente = saldoPendiente;
        this.cuotasPagadas = cuotasPagadas;
    }
}

    // Registra un préstamo pendiente de acreditación.
    public static synchronized boolean registrarPrestamoDesdeSolicitud(
            String idSolicitud) throws IOException {

        if (idSolicitud == null || idSolicitud.isBlank()) {
            throw new IllegalArgumentException(
                    "El ID de solicitud no es válido.");
        }

        if (tienePrestamoRegistrado(idSolicitud)) {
            return false;
        }

        Path archivoSolicitudes =
                Path.of("solicitudes_prestamo.csv");

        if (!Files.exists(archivoSolicitudes)) {
            return false;
        }

        List<String> solicitudes = Files.readAllLines(
                archivoSolicitudes, StandardCharsets.UTF_8);

        String[] solicitudEncontrada = null;

        for (int i = 1; i < solicitudes.size(); i++) {

            String[] datos = solicitudes.get(i).split(";", -1);

            if (datos.length != 10) {
                continue;
            }

            if (datos[0].trim().equals(idSolicitud)) {

                if (!datos[9].trim().equalsIgnoreCase("PENDIENTE")) {
                    return false;
                }

                solicitudEncontrada = datos;
                break;
            }
        }

        if (solicitudEncontrada == null) {
            return false;
        }

        BigDecimal monto = new BigDecimal(
                solicitudEncontrada[4].trim());

        int plazo = Integer.parseInt(
                solicitudEncontrada[5].trim());

        BigDecimal mensualidad = new BigDecimal(
                solicitudEncontrada[6].trim());

        BigDecimal total = new BigDecimal(
                solicitudEncontrada[8].trim());

        if (monto.compareTo(BigDecimal.ZERO) <= 0
                || mensualidad.compareTo(BigDecimal.ZERO) <= 0
                || total.compareTo(BigDecimal.ZERO) <= 0
                || plazo <= 0) {

            throw new IllegalArgumentException(
                    "Los datos financieros de la solicitud no son válidos.");
        }

        boolean nuevoArchivo =
                !Files.exists(ARCHIVO)
                || Files.size(ARCHIVO) == 0;

        try (java.io.BufferedWriter bw = Files.newBufferedWriter(
                ARCHIVO,
                StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND)) {

            if (nuevoArchivo) {
                bw.write(ENCABEZADO);
                bw.newLine();
            }

            String idPrestamo = UUID.randomUUID().toString();

            String fecha = LocalDateTime.now()
                    .format(FORMATO_FECHA);

            bw.write(idPrestamo + ";"
                    + idSolicitud + ";"
                    + solicitudEncontrada[2].trim() + ";"
                    + fecha + ";"
                    + monto.toPlainString() + ";"
                    + plazo + ";"
                    + mensualidad.toPlainString() + ";"
                    + total.toPlainString() + ";"
                    + "0;"
                    + "PENDIENTE_ACREDITACION");

            bw.newLine();
        }

        return true;
    }

// Obtiene los préstamos activos de un cliente.
public static synchronized List<Prestamo> obtenerPrestamosActivos(
        String idCliente) throws IOException {

    List<Prestamo> prestamos = new java.util.ArrayList<>();

    if (idCliente == null || idCliente.isBlank()
            || !Files.exists(ARCHIVO)) {
        return prestamos;
    }

    List<String> lineas = Files.readAllLines(
            ARCHIVO, StandardCharsets.UTF_8);

    for (int i = 1; i < lineas.size(); i++) {

        String[] datos = lineas.get(i).split(";", -1);

        if (datos.length != 10) {
            continue;
        }

        if (datos[2].trim().equals(idCliente)
                && datos[9].trim().equalsIgnoreCase("ACTIVO")) {

            Prestamo prestamo = new Prestamo(
                    datos[0].trim(),
                    new BigDecimal(datos[4].trim()),
                    new BigDecimal(datos[6].trim()),
                    new BigDecimal(datos[7].trim()),
                    Integer.parseInt(datos[8].trim())
            );

            prestamos.add(prestamo);
        }
    }

    return prestamos;
}


// Registra el pago de una mensualidad de un préstamo.
public static synchronized BigDecimal registrarPagoMensualidad(
        String idPrestamo) throws IOException {

    if (idPrestamo == null || idPrestamo.isBlank()
            || !Files.exists(ARCHIVO)) {
        return null;
    }

    List<String> lineas = Files.readAllLines(
            ARCHIVO, StandardCharsets.UTF_8);

    for (int i = 1; i < lineas.size(); i++) {

        String[] datos = lineas.get(i).split(";", -1);

        if (datos.length != 10) {
            continue;
        }

        if (datos[0].trim().equals(idPrestamo)) {

            // Solo permite pagar préstamos activos.
            if (!datos[9].trim().equalsIgnoreCase("ACTIVO")) {
                return null;
            }

            BigDecimal mensualidad =
                    new BigDecimal(datos[6].trim());

            BigDecimal saldoPendiente =
                    new BigDecimal(datos[7].trim());

            int cuotasPagadas =
                    Integer.parseInt(datos[8].trim());

            if (mensualidad.compareTo(BigDecimal.ZERO) <= 0
                    || saldoPendiente.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }

            // Evita cobrar más de lo que queda pendiente.
            BigDecimal pago = mensualidad.min(saldoPendiente);

            BigDecimal nuevoSaldo =
                    saldoPendiente.subtract(pago);

            int nuevasCuotas = cuotasPagadas + 1;

            datos[7] = nuevoSaldo.toPlainString();
            datos[8] = String.valueOf(nuevasCuotas);

            if (nuevoSaldo.compareTo(BigDecimal.ZERO) <= 0) {
                datos[9] = "PAGADO";
            }

            lineas.set(i, String.join(";", datos));

            guardarArchivo(lineas);

            return pago;
        }
    }

    return null;
}


    // Comprueba si una solicitud ya tiene un préstamo registrado.
    public static synchronized boolean tienePrestamoRegistrado(
            String idSolicitud) throws IOException {

        if (idSolicitud == null || idSolicitud.isBlank()
                || !Files.exists(ARCHIVO)) {
            return false;
        }

        List<String> lineas = Files.readAllLines(
                ARCHIVO, StandardCharsets.UTF_8);

        for (int i = 1; i < lineas.size(); i++) {

            String[] datos = lineas.get(i).split(";", -1);

            if (datos.length == 10
                    && datos[1].trim().equals(idSolicitud)) {
                return true;
            }
        }

        return false;
    }

   
    // Marca que el proceso de acreditación ha comenzado.
    public static synchronized boolean iniciarAcreditacion(
            String idSolicitud) throws IOException {

        return actualizarEstado(
                idSolicitud,
                "PENDIENTE_ACREDITACION",
                "ACREDITACION_INICIADA");
    }
    
     // Confirma que el dinero ya fue acreditado al cliente.
    public static synchronized boolean confirmarAcreditacion(
            String idSolicitud) throws IOException {

        return actualizarEstado(
                idSolicitud,
                "ACREDITACION_INICIADA",
                "ACREDITADO");
    }

    // Activa el préstamo después de confirmar la acreditación.
    public static synchronized boolean activarPrestamo(
            String idSolicitud) throws IOException {

        return actualizarEstado(
                idSolicitud,
                "ACREDITADO",
                "ACTIVO");
    }


    // Cambia el estado de un préstamo.
    private static boolean actualizarEstado(
            String idSolicitud,
            String estadoActual,
            String nuevoEstado) throws IOException {

        if (!Files.exists(ARCHIVO)) {
            return false;
        }

        List<String> lineas = Files.readAllLines(
                ARCHIVO, StandardCharsets.UTF_8);

        boolean encontrado = false;

        for (int i = 1; i < lineas.size(); i++) {

            String[] datos = lineas.get(i).split(";", -1);

            if (datos.length != 10) {
                continue;
            }

            if (datos[1].trim().equals(idSolicitud)) {

                if (datos[9].trim().equalsIgnoreCase(nuevoEstado)) {
                    return true;
                }

                if (!datos[9].trim().equalsIgnoreCase(estadoActual)) {
                    return false;
                }

                datos[9] = nuevoEstado;
                lineas.set(i, String.join(";", datos));

                encontrado = true;
                break;
            }
        }

        if (encontrado) {
            guardarArchivo(lineas);
        }

        return encontrado;
    }

    // Elimina únicamente un préstamo que todavía no fue acreditado.
    private static boolean eliminarRegistro(
            String idSolicitud,
            String estadoPermitido) throws IOException {

        if (!Files.exists(ARCHIVO)) {
            return false;
        }

        List<String> lineas = Files.readAllLines(
                ARCHIVO, StandardCharsets.UTF_8);

        boolean encontrado = false;

        for (int i = 1; i < lineas.size(); i++) {

            String[] datos = lineas.get(i).split(";", -1);

            if (datos.length == 10
                    && datos[1].trim().equals(idSolicitud)) {

                if (!datos[9].trim().equalsIgnoreCase(estadoPermitido)) {
                    return false;
                }

                lineas.remove(i);
                encontrado = true;
                break;
            }
        }

        if (encontrado) {
            guardarArchivo(lineas);
        }

        return encontrado;
    }

    // Guarda las modificaciones reemplazando el archivo anterior.
    private static void guardarArchivo(
            List<String> lineas) throws IOException {

        Files.write(
                TEMPORAL,
                lineas,
                StandardCharsets.UTF_8);

        try {
            Files.move(
                    TEMPORAL,
                    ARCHIVO,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);

        } catch (java.nio.file.AtomicMoveNotSupportedException ex) {

            Files.move(
                    TEMPORAL,
                    ARCHIVO,
                    StandardCopyOption.REPLACE_EXISTING);
        }
    }
}

