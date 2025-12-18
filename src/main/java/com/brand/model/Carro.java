package com.brand.model;

import java.time.LocalDateTime;

import com.brand.enums.TipoVehiculo;

public class Carro extends Vehiculo {

    public Carro(String placa, String modelo, LocalDateTime horaIngreso) {
        super(placa, modelo, horaIngreso, TipoVehiculo.SEDAN);
    }

}
