package pl.vistula.crud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.vistula.crud.model.Customer;

import java.util.List;

/**
 * Data access layer. Spring Data JPA generates the implementation automatically.
 * JpaRepository already provides findAll, findById, save, deleteById, existsById, count, ...
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Filtering by name. Spring builds the SQL from the method name:
     * WHERE lower(first_name) LIKE lower('%x%') OR lower(last_name) LIKE lower('%y%')
     */
    List<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName,
                                                                                    String lastName);
}
