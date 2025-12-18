package com.brand.service;

import com.brand.factory.VehiculoFactory;
import com.brand.model.Vehiculo;
import com.brand.repository.ParqueaderoDatos;
import com.brand.view.IValidarPago;
import com.brand.view.IValidarTipo;

public class ParqueaderoFacade {

    private final GestorIngreso gestorIngreso;
    private final GestorSalida gestorSalida;
    private final ParqueaderoDatos repositorio;
    private final IValidarPago validadorPago;
    private final IValidarTipo validadorTipo;

    public ParqueaderoFacade(IValidarPago validadorPago, IValidarTipo validadorTipo) {
        gestorIngreso = new GestorIngreso();
        gestorSalida = new GestorSalida(gestorIngreso);
        repositorio = ParqueaderoDatos.getInstance();
        this.validadorPago = validadorPago;
        this.validadorTipo = validadorTipo;
    }

    private boolean verificarIngreso(String placa) {
        return gestorIngreso.registrarIngreso(placa);
    }

    private boolean verificarSalida(String placa) {
        return gestorSalida.validarSalida(placa);
    }

    public String registrarVehiculoIngreso(String placa) {
        if (!verificarIngreso(placa)) {
            return "Error: La placa " + placa + " ya esta dentro del Parqueadero.";
        }

        if (!repositorio.existePlaca(placa)) {
            // NUEVO
            var modeloVehiculo = validadorTipo.seleccionarModelo(placa);
            var tipoVehiculo = validadorTipo.seleccionarTipoVehiculo();
            try {
                Vehiculo vehiculo = VehiculoFactory.crearVehiculo(tipoVehiculo, placa, modeloVehiculo);
                repositorio.guardar(vehiculo);

                return "Vehículo registrado exitosamente.";
            } catch (Exception e) {
                return e.getMessage();
            }
        }

        // Conclusion => Si existe y No esta dentro del Parqueadero
        repositorio.registrarIngreso(placa);
        return "Vehículo registrado exitosamente.";
    }

    public String procesarVehiculoSalida(String placa) {
        if(!verificarSalida(placa)) {
            return "Error: La placa " + placa + " NO esta dentro del Parqueadero.";
        }

        try {
            var costoTotal = gestorSalida.calcularCosto(repositorio.buscar(placa));
            int montoPagado = validadorPago.validarPago(costoTotal);
            if (montoPagado < 1) {
                return "Error: al procesar el pago del vehiculo con placas: " + placa;
            }

            /// PAAGOOOOOOOOO
            gestorSalida.procesarSalida(placa);
            return "Gracias por utilizarnos como ella uso el sistema.\nVehiculo con placas:"
                    + placa + " Saliendoooooooo.";

        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
