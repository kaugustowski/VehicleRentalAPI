package pl.wizyg.VehicleRental.vehicles.industrial;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@Table(name = "road_roller")
@JsonTypeName("roadRoller")
public class RoadRoller extends IndustrialVehicle {

    private int rollingForce;
}
