package pl.wizyg.VehicleRental.vehicles.industrial;

import lombok.Data;
import lombok.EqualsAndHashCode;
import pl.wizyg.VehicleRental.vehicles.Vehicle;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
public abstract class IndustrialVehicle extends Vehicle {

    @Column(name = "engine_power")
    private int enginePower;

    @Column(name = "transport_cost")
    private int transportCost;

    @Column(name = "mass_kg")
    private int massKg;
}
