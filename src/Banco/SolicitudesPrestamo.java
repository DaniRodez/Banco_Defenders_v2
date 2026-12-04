
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Banco;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.List;

public class SolicitudesPrestamo {

    private static final Path ARCHIVO =
            Path.of("solicitudes_prestamo.csv");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Guarda una nueva solicitud de préstamo.
    public static void guardarSolicitud(
            controlador.Usuario usuario,
            BigDecimal monto,
            int plazo,
            BigDecimal mensualidad,
            BigDecimal intereses,
            BigDecimal total) throws IOException {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "No se identificó al cliente.");
        }

        boolean nuevoArchivo =
                !Files.exists(ARCHIVO)
                || Files.size(ARCHIVO) == 0;

        try (BufferedWriter bw = Files.newBufferedWriter(
                ARCHIVO,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            if (nuevoArchivo) {
                bw.write("ID_SOLICITUD;FECHA;ID_CLIENTE;NOMBRE;"
                        + "MONTO;PLAZO;MENSUALIDAD;INTERESES;"
                        + "TOTAL;ESTADO");
                bw.newLine();
            }

            String id = UUID.randomUUID().toString();

            String fecha = LocalDateTime.now()
                    .format(FORMATO_FECHA);

            String nombre = (usuario.nombre + " "
                    + usuario.apellido).replace(";", ",");

            bw.write(id + ";"
                    + fecha + ";"
                    + usuario.id + ";"
                    + nombre + ";"
                    + monto.toPlainString() + ";"
                    + plazo + ";"
                    + mensualidad.toPlainString() + ";"
                    + intereses.toPlainString() + ";"
                    + total.toPlainString() + ";"
                    + "PENDIENTE");

            bw.newLine();
        }
    }

    // Actualiza el estado de una solicitud de préstamo.
    public static boolean actualizarEstado(
            String idSolicitud,
            String nuevoEstado) throws IOException {

        if (idSolicitud == null || idSolicitud.isBlank()) {
            throw new IllegalArgumentException(
                    "El ID de la solicitud no es válido.");
        }

        if (!"APROBADA".equalsIgnoreCase(nuevoEstado)
                && !"RECHAZADA".equalsIgnoreCase(nuevoEstado)) {
            throw new IllegalArgumentException(
                    "El estado debe ser APROBADA o RECHAZADA.");
        }

        if (!Files.exists(ARCHIVO)) {
            return false;
        }

        List<String> lineas = Files.readAllLines(
                ARCHIVO, StandardCharsets.UTF_8);

        boolean encontrada = false;

        for (int i = 1; i < lineas.size(); i++) {

            String[] partes = lineas.get(i).split(";", -1);

            if (partes.length != 10) {
                continue;
            }

            if (partes[0].trim().equals(idSolicitud)) {

                // Solo permite cambiar solicitudes pendientes.
                if (!"PENDIENTE".equalsIgnoreCase(
                        partes[9].trim())) {
                    return false;
                }

                partes[9] = nuevoEstado.toUpperCase();

                lineas.set(i, String.join(";", partes));

                encontrada = true;
                break;
            }
        }

        if (encontrada) {
            Files.write(
                    ARCHIVO,
                    lineas,
                    StandardCharsets.UTF_8);
        }

        return encontrada;
    }
}
