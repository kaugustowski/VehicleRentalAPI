package pl.wizyg.VehicleRental.rentals;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wizyg.VehicleRental.customers.Customer;
import pl.wizyg.VehicleRental.customers.CustomerNotFoundException;
import pl.wizyg.VehicleRental.customers.CustomerService;
import pl.wizyg.VehicleRental.vehicles.Vehicle;
import pl.wizyg.VehicleRental.vehicles.VehicleNotFoundException;
import pl.wizyg.VehicleRental.vehicles.VehicleService;

import java.time.LocalDate;
import java.util.List;

@Service
public class DefaultRentalService implements RentalService {

    private final RentalRepository rentalRepository;

    private final VehicleService vehicleService;

    private final CustomerService customerService;

    public DefaultRentalService(RentalRepository rentalRepository, VehicleService vehicleService, CustomerService customerService) {
        this.rentalRepository = rentalRepository;
        this.vehicleService = vehicleService;
        this.customerService = customerService;
    }

    @Override
    public Rental getRental(int id) throws RentalNotFoundException {
        return rentalRepository.findById(id).orElseThrow(() -> new RentalNotFoundException("Rental with id:" + id + " not found"));
    }

    @Override
    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }

    @Override
    @Transactional
    public Rental addRental(RentalDTO rentalDTO) throws CustomerNotFoundException, VehicleNotFoundException, RentalsOverlapException {
        requireNonNull(rentalDTO.getStartDate(), "startDate");
        requireNonNull(rentalDTO.getEndDate(), "endDate");
        requireNonNull(rentalDTO.getCustomerId(), "customerId");
        requireNonNull(rentalDTO.getVehicleId(), "vehicleId");

        Rental rental = new Rental(rentalDTO.getStartDate(),
                rentalDTO.getEndDate(),
                Boolean.TRUE.equals(rentalDTO.getWithTransport()),
                customerService.getCustomer(rentalDTO.getCustomerId()),
                vehicleService.getVehicle(rentalDTO.getVehicleId()));

        validateDates(rental.getStartDate(), rental.getEndDate());
        ensureNoOverlap(null, rental.getVehicle().getId(), rental.getStartDate(), rental.getEndDate());
        return rentalRepository.save(rental);
    }

    @Override
    public List<Rental> getOverlappingRentals(Rental rental) {
        return findOverlapping(rental.getVehicle().getId(), rental.getStartDate(), rental.getEndDate());
    }

    private List<Rental> findOverlapping(Integer vehicleId, LocalDate startDate, LocalDate endDate) {
        return rentalRepository.findAllByVehicle_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                vehicleId, endDate, startDate);
    }

    /** Rentals are inclusive on both ends, so sharing a single day is an overlap. A rental never overlaps itself. */
    private void ensureNoOverlap(Integer rentalId, Integer vehicleId, LocalDate startDate, LocalDate endDate) throws RentalsOverlapException {
        boolean overlaps = findOverlapping(vehicleId, startDate, endDate).stream()
                .anyMatch(other -> rentalId == null || !rentalId.equals(other.getId()));
        if (overlaps)
            throw new RentalsOverlapException("Rental overlaps with existing one!");
    }

    private static void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate))
            throw new IllegalArgumentException("End date must not be before start date");
    }

    private static void requireNonNull(Object value, String field) {
        if (value == null)
            throw new IllegalArgumentException(field + " is required");
    }


    @Override
    public List<Rental> getCustomerRentals(int id, CustomerRentalQuery query) {
        return rentalRepository.findByCustomer_IdAndStartDateAfterAndStartDateBeforeAndEndDateAfterAndEndDateBefore(
                id,
                query.getStartDateAfter(),
                query.getStartDateBefore(),
                query.getEndDateAfter(),
                query.getEndDateBefore());
    }

    @Override
    public List<Rental> getCustomerRentals(String email) {
        return rentalRepository.findAllByCustomer_Email(email);
    }

    @Override
    public List<Rental> getVehicleRentals(int vehicleId) {
        return rentalRepository.findAllByVehicle_Id(vehicleId);
    }

    @Override
    public List<Rental> getRentalsByStartDate(LocalDate startDate) {
        return rentalRepository.findAllByStartDate(startDate);
    }

    @Override
    public List<Rental> getRentalsByEndDate(LocalDate endDate) {
        return rentalRepository.findAllByEndDate(endDate);
    }

    @Override
    public Rental getRentalByCustomerIdAndStartDate(int id, LocalDate startDate) throws RentalNotFoundException {
        return rentalRepository.findByCustomer_IdAndStartDate(id, startDate).orElseThrow(RentalNotFoundException::new);
    }

    @Override
    public Rental getRentalByCustomerIdAndEndDate(int id, LocalDate endDate) throws RentalNotFoundException {
        return rentalRepository.findByCustomer_IdAndEndDate(id, endDate).orElseThrow(RentalNotFoundException::new);
    }

    @Override
    public void deleteRental(int rentalId) throws RentalNotFoundException {
        Rental rental = getRental(rentalId);
        rentalRepository.delete(rental);
    }

    @Override
    @Transactional
    public Rental updateRental(int rentalId, RentalDTO rentalDTO) throws CustomerNotFoundException, VehicleNotFoundException, RentalNotFoundException, RentalsOverlapException {

        Rental rental = getRental(rentalId);

        Customer customer = rentalDTO.getCustomerId() != null ? customerService.getCustomer(rentalDTO.getCustomerId()) : rental.getCustomer();
        Vehicle vehicle = rentalDTO.getVehicleId() != null ? vehicleService.getVehicle(rentalDTO.getVehicleId()) : rental.getVehicle();
        LocalDate startDate = rentalDTO.getStartDate() != null ? rentalDTO.getStartDate() : rental.getStartDate();
        LocalDate endDate = rentalDTO.getEndDate() != null ? rentalDTO.getEndDate() : rental.getEndDate();

        // validate before touching the managed entity, otherwise the overlap query would auto-flush half-applied changes
        validateDates(startDate, endDate);
        ensureNoOverlap(rentalId, vehicle.getId(), startDate, endDate);

        rental.setCustomer(customer);
        rental.setVehicle(vehicle);
        rental.setStartDate(startDate);
        rental.setEndDate(endDate);
        if (rentalDTO.getWithTransport() != null)
            rental.setWithTransport(rentalDTO.getWithTransport());

        return rentalRepository.save(rental);
    }
}
