package com.brand.service;

import java.time.Duration;
import java.time.LocalDateTime;

import com.brand.model.Vehiculo;

public class GestorSalida {

    private IValidator vIValidator;
    private ServicioFacturacion sFacturacion;

    public GestorSalida(IValidator vIValidator) {
        this.vIValidator = vIValidator;
        sFacturacion = new ServicioFacturacion();
    }

    public double calcularCosto(Vehiculo vehiculo) throws Exception {
        var hIngreso = vehiculo.getHoraIngreso();
        var hSalida = LocalDateTime.now();

        if (hSalida.isBefore(hIngreso)) {
            System.out.println("Hay un problema!");
            throw new Exception("Error: La hora de salida es anterior a la de ingreso.");
        }

        Duration duracion = Duration.between(hIngreso, hSalida);

        long minutos = duracion.toMinutes(); // Toda la duracion en minutos 125 minutos

        long horasACobrar = (long) Math.ceil(minutos / 60.0); // 125 /60 = 2 -> 3

        if (horasACobrar == 0) {
            horasACobrar = 1;
        }

        double totalAPagar = vehiculo.getTipoVehiculo().getTarifaPorTiempo() * horasACobrar;

        mostrarRecibo(vehiculo, duracion, horasACobrar, vehiculo.getTipoVehiculo().getTarifaPorTiempo(), totalAPagar);
        return totalAPagar;
    }

    private void mostrarRecibo(Vehiculo vehiculo, Duration duracion, long horasACobrar,
            double tarifaHora, double totalPagar) {
        System.out.println("--- RESUMEN DE SALIDA ---");
        System.out.println("Vehículo: " + vehiculo.getPlaca() + " (" + vehiculo.getTipoVehiculo() + ")");
        System.out.println("Tiempo total: " + formatDuration(duracion));
        System.out.println("Horas cobradas: " + horasACobrar);
        System.out.println("Tarifa x Hora: $" + tarifaHora);
        System.out.println("Total a Pagar: $" + totalPagar);
        System.out.println("-------------------------");
        sFacturacion.facturar(vehiculo, vehiculo.getPlaca(), totalPagar, horasACobrar);
    }

    

    private String formatDuration(Duration duration) {
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        return hours + " hrs, " + minutes + " min";
    }

    public void procesarSalida(String placa) {
        System.out.println("Procesando Salida\nPorque Saliendo es Saliendo");
        vIValidator.realizarSalida(placa);
    }

    public boolean validarSalida(String placa) {
        return vIValidator.exitePlaca(placa);
    }
}
