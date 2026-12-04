/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package controlador;

import Amortizacion.MotorAmortizacion;
import Amortizacion.TablaAmortizacion;
import java.math.BigDecimal;
import controlador.ControladorAmortizacion;

/**
 * Controlador encargado de gestionar los cálculos
 * de amortización y comunicarse con la biblioteca.
 */
public class ControladorAmortizacion {

    private final MotorAmortizacion motor;

    public ControladorAmortizacion() {
        motor = new MotorAmortizacion();
    }

    /**
     * Calcula la tabla de amortización de un préstamo.
     *
     * @param monto cantidad solicitada
     * @param plazo plazo en meses
     * @return tabla de amortización calculada
     */
    public TablaAmortizacion calcularAmortizacion(
            BigDecimal monto, int plazo) {

        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser mayor que cero.");
        }

        return motor.calcularTabla(monto, plazo);
    }
}
