package pl.wizyg.VehicleRental.RESTapi.errorhandling;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.wizyg.VehicleRental.customers.CustomerNotFoundException;
import pl.wizyg.VehicleRental.rentals.RentalNotFoundException;
import pl.wizyg.VehicleRental.rentals.RentalsOverlapException;
import pl.wizyg.VehicleRental.vehicles.VehicleNotFoundException;

import jakarta.validation.ConstraintViolationException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestControllerAdvice
public class RestResponseExceptionHandler {

    @ResponseStatus(CONFLICT)
    @ExceptionHandler(value = RentalsOverlapException.class)
    public ExceptionResponse handleRentalOverlapException(RentalsOverlapException e) {
        return new ExceptionResponse(e.getMessage(), System.currentTimeMillis());
    }

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler(value = {CustomerNotFoundException.class, VehicleNotFoundException.class, RentalNotFoundException.class})
    public ExceptionResponse handleException(Exception e) {
        return new ExceptionResponse(e.getMessage(), System.currentTimeMillis());
    }

    @ResponseStatus(CONFLICT)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ExceptionResponse handleDataIntegrity(DataIntegrityViolationException e) {
        return new ExceptionResponse("Operation violates data integrity (e.g. the resource is still referenced by rentals, or the rental overlaps another one)",
                System.currentTimeMillis());
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ExceptionResponse handleInvalidBody(MethodArgumentNotValidException e) {
        String details = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage())
                .collect(java.util.stream.Collectors.joining("; "));
        return new ExceptionResponse("Validation failed: " + details, System.currentTimeMillis());
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
    public ExceptionResponse handleBadRequest(Exception e) {
        return new ExceptionResponse(e.getMessage(), System.currentTimeMillis());
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ExceptionResponse handleUnreadableBody(HttpMessageNotReadableException e) {
        return new ExceptionResponse("Malformed or unreadable request body", System.currentTimeMillis());
    }

}
