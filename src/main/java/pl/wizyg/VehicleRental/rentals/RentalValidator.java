package pl.wizyg.VehicleRental.rentals;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RentalValidator implements ConstraintValidator<ValidRentalDates, Rental> {

    @Override
    public void initialize(ValidRentalDates constraintAnnotation) {

    }

    @Override
    public boolean isValid(Rental value, ConstraintValidatorContext context) {
        if (value == null || value.getStartDate() == null || value.getEndDate() == null) {
            return true; // missing dates are reported by @NotNull
        }
        return !value.getEndDate().isBefore(value.getStartDate());
    }
}
