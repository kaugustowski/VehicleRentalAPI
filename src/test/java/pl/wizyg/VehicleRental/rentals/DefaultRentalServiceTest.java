package pl.wizyg.VehicleRental.rentals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wizyg.VehicleRental.customers.CustomerNotFoundException;
import pl.wizyg.VehicleRental.customers.CustomerService;
import pl.wizyg.VehicleRental.vehicles.Vehicle;
import pl.wizyg.VehicleRental.vehicles.VehicleNotFoundException;
import pl.wizyg.VehicleRental.vehicles.VehicleService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class DefaultRentalServiceTest {

    DefaultRentalService rentalService;
    VehicleService vehicleService;
    RentalRepository rentalRepository;


    @BeforeEach
    void initialize() {

        vehicleService = mock(VehicleService.class);
        rentalRepository = mock(RentalRepository.class);

        rentalService = new DefaultRentalService(rentalRepository,
                vehicleService,
                mock(CustomerService.class));
    }

    @Test
    public void addingOverlappingRentalShouldThrowException() throws VehicleNotFoundException, RentalsOverlapException, CustomerNotFoundException {
        //given there are some rental(s)

        int anyCustomerId = 1;
        int vehicleId = 1;
        Vehicle vehicle = someVehicleWithId(vehicleId);
        when(vehicleService.getVehicle(vehicleId)).thenReturn(vehicle);
        when(rentalRepository.findAllByVehicle_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(eq(vehicleId), any(), any()))
                .thenReturn(List.of(rentalForVehicle(vehicle)));
        //when overlapping rental is added
        var overlappingRental = RentalDTO.builder()
                .customerId(anyCustomerId)
                .vehicleId(vehicleId)
                .startDate(LocalDate.of(2020, 5, 1))
                .endDate(LocalDate.of(2020, 5, 3))
                .build();

        //then exception is thrown
        assertThatThrownBy(() -> rentalService.addRental(overlappingRental)).isInstanceOf(RentalsOverlapException.class);
    }

    @Test
    public void addingRentalWithEndBeforeStartShouldBeRejected() throws Exception {
        when(vehicleService.getVehicle(1)).thenReturn(someVehicleWithId(1));
        var dto = RentalDTO.builder().customerId(1).vehicleId(1)
                .startDate(LocalDate.of(2020, 5, 3))
                .endDate(LocalDate.of(2020, 5, 1))
                .build();

        assertThatThrownBy(() -> rentalService.addRental(dto)).isInstanceOf(IllegalArgumentException.class);
        verify(rentalRepository, never()).save(any());
    }

    @Test
    public void addingRentalWithoutDatesShouldBeRejected() {
        var dto = RentalDTO.builder().customerId(1).vehicleId(1).build();

        assertThatThrownBy(() -> rentalService.addRental(dto)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    public void addingNonOverlappingRentalShouldSaveIt() throws Exception {
        Vehicle vehicle = someVehicleWithId(1);
        when(vehicleService.getVehicle(1)).thenReturn(vehicle);
        when(rentalRepository.findAllByVehicle_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(eq(1), any(), any()))
                .thenReturn(List.of());
        when(rentalRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        var dto = RentalDTO.builder().customerId(1).vehicleId(1)
                .startDate(LocalDate.of(2020, 5, 1))
                .endDate(LocalDate.of(2020, 5, 3))
                .build();

        Rental saved = rentalService.addRental(dto);

        assertThat(saved.getWithTransport()).isFalse();
        verify(rentalRepository).save(saved);
    }

    @Test
    public void overlapQueryIsInclusiveSoBackToBackSameDayRentalsConflict() throws Exception {
        Vehicle vehicle = someVehicleWithId(1);
        when(vehicleService.getVehicle(1)).thenReturn(vehicle);
        var dto = RentalDTO.builder().customerId(1).vehicleId(1)
                .startDate(LocalDate.of(2020, 5, 3))
                .endDate(LocalDate.of(2020, 5, 5))
                .build();

        rentalService.addRental(dto);

        // existing rental ending 2020-05-03 must be found: start <= new end AND end >= new start
        verify(rentalRepository).findAllByVehicle_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                1, LocalDate.of(2020, 5, 5), LocalDate.of(2020, 5, 3));
    }

    @Test
    public void updatingRentalShouldPersistChanges() throws Exception {
        Vehicle vehicle = someVehicleWithId(1);
        Rental existing = new Rental(LocalDate.of(2020, 5, 1), LocalDate.of(2020, 5, 3), false, null, vehicle);
        existing.setId(10);
        when(rentalRepository.findById(10)).thenReturn(java.util.Optional.of(existing));
        // the only overlapping rental is the one being updated
        when(rentalRepository.findAllByVehicle_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(eq(1), any(), any()))
                .thenReturn(List.of(existing));
        when(rentalRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        var patch = new RentalDTO(null, LocalDate.of(2020, 5, 4), null, null);

        Rental updated = rentalService.updateRental(10, patch);

        assertThat(updated.getEndDate()).isEqualTo(LocalDate.of(2020, 5, 4));
        verify(rentalRepository).save(existing);
    }

    @Test
    public void updatingRentalIntoAnotherRentalShouldThrowOverlap() throws Exception {
        Vehicle vehicle = someVehicleWithId(1);
        Rental existing = new Rental(LocalDate.of(2020, 5, 1), LocalDate.of(2020, 5, 3), false, null, vehicle);
        existing.setId(10);
        Rental other = new Rental(LocalDate.of(2020, 5, 4), LocalDate.of(2020, 5, 6), false, null, vehicle);
        other.setId(11);
        when(rentalRepository.findById(10)).thenReturn(java.util.Optional.of(existing));
        when(rentalRepository.findAllByVehicle_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(eq(1), any(), any()))
                .thenReturn(List.of(existing, other));
        var patch = new RentalDTO(null, LocalDate.of(2020, 5, 5), null, null);

        assertThatThrownBy(() -> rentalService.updateRental(10, patch)).isInstanceOf(RentalsOverlapException.class);
        verify(rentalRepository, never()).save(any());
    }

    private Rental rentalForVehicle(Vehicle vehicle) {
        return new Rental(null, null, null, null, vehicle);
    }

    private Vehicle someVehicleWithId(int vehicleId) {
        return new Vehicle() {

            @Override
            public int getTransportCost() {
                return 0;
            }

            @Override
            public Integer getId() {
                return vehicleId;
            }
        };
    }


}