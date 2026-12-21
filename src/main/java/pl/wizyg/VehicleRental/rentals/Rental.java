package pl.wizyg.VehicleRental.rentals;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import pl.wizyg.VehicleRental.customers.Customer;
import pl.wizyg.VehicleRental.vehicles.Vehicle;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

import static java.time.temporal.ChronoUnit.DAYS;

@Data
@NoArgsConstructor
@Entity
@Table(name = "rental")
@ValidRentalDates(message = "End date must not be before start date")
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull
    @Column(name = "start_date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull
    @Column(name = "end_date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Column(name = "with_transport")
    private Boolean withTransport;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    public Rental(@NotNull LocalDate startDate, LocalDate endDate, Boolean withTransport, Customer customer, Vehicle vehicle) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.withTransport = withTransport;
        this.customer = customer;
        this.vehicle = vehicle;
    }

    public int getNumberOfRentalDays() {
        return (int) (DAYS.between(startDate, endDate) + 1);
    }

    public int getTotalCost() {
        return getTransportCost() + getRentalCost();
    }

    public int getTransportCost() {
        return Boolean.TRUE.equals(withTransport) ? vehicle.getTransportCost() : 0;
    }

    public int getRentalCost() {
        return getNumberOfRentalDays() * vehicle.getDailyRentalPrice();
    }
}
