package pl.wizyg.VehicleRental.rentals;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Integer> {

    List<Rental> findAllByStartDate(LocalDate startDate);

    List<Rental> findAllByEndDate(LocalDate endDate);

    List<Rental> findAllByCustomer_Id(Integer customerId);

    List<Rental> findAllByVehicle_Id(Integer vehicleId);

    List<Rental> findAllByCustomer_Email(String email);

    Optional<Rental> findByCustomer_IdAndStartDate(Integer customerId, LocalDate startDate);

    Optional<Rental> findByCustomer_IdAndEndDate(Integer customerId, LocalDate endDate);

    List<Rental> findByCustomer_IdAndStartDateAfter(Integer customerId, LocalDate startDate);

    List<Rental> findByCustomer_IdAndEndDateAfter(Integer customerId, LocalDate endDate);

    List<Rental> findByCustomer_IdAndStartDateBefore(Integer customerId, LocalDate startDate);

    List<Rental> findByCustomer_IdAndEndDateBefore(Integer customerId, LocalDate endDate);

    /**
     * Rentals of the vehicle whose (inclusive) date range intersects [startDate, endDate].
     * Parameters: the vehicle id, the END of the new range and the START of the new range.
     */
    List<Rental> findAllByVehicle_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Integer vehicleId, LocalDate endDate, LocalDate startDate);

    List<Rental> findByCustomer_IdAndStartDateAfterAndStartDateBeforeAndEndDateAfterAndEndDateBefore(Integer customerId,
                                                                                                     LocalDate startDateAfter,
                                                                                                     LocalDate startDateBefore,
                                                                                                     LocalDate endDateAfter,
                                                                                                     LocalDate endDateBefore);


}
