package pl.wizyg.VehicleRental.vehicles.industrial;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
public class ReachStacker extends IndustrialVehicle {

    @Column(name = "reach_m")
    private double reach;

    @Column(name = "lift_weight_kg")
    private int liftWeight;

}
