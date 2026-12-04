package pl.vistula.crud.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.vistula.crud.model.Customer;
import pl.vistula.crud.repository.CustomerRepository;

import java.util.List;

/**
 * Business logic layer. Used by BOTH the REST controller and the GUI controller,
 * so the API and the graphical interface always work on the same data.
 */
@Service
public class CustomerService {

    private final CustomerRepository repository;

    // Constructor injection - Spring passes the repository bean here
    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> findAll() {
        return repository.findAll();
    }

    /** Returns customers whose first name OR last name contains the given text (case-insensitive). */
    public List<Customer> searchByName(String name) {
        String text = name.trim();
        return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(text, text);
    }

    public Customer findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Transactional
    public Customer create(Customer customer) {
        customer.setId(null); // always create a new row, never overwrite an existing one
        return repository.save(customer);
    }

    @Transactional
    public Customer update(Long id, Customer newData) {
        Customer existing = findById(id); // throws 404 if the customer does not exist
        existing.setFirstName(newData.getFirstName());
        existing.setLastName(newData.getLastName());
        existing.setEmail(newData.getEmail());
        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CustomerNotFoundException(id);
        }
        repository.deleteById(id);
    }

    public long count() {
        return repository.count();
    }
}
