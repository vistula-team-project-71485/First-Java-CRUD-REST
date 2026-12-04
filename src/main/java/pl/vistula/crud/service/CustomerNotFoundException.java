package pl.vistula.crud.service;

/**
 * Thrown when a customer with the given ID does not exist.
 * GlobalExceptionHandler turns it into "404 Not Found" for the REST API.
 */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long id) {
        super("Customer with id " + id + " not found");
    }
}
