package pl.vistula.crud.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.vistula.crud.model.Customer;
import pl.vistula.crud.service.CustomerService;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * REST API for customers. All responses are JSON.
 *
 * GET    /api/customers            -> 200 list of all customers
 * GET    /api/customers?name=John  -> 200 filtered list
 * GET    /api/customers/{id}       -> 200 customer, 404 if not found
 * POST   /api/customers            -> 201 created customer, 400 if invalid
 * PUT    /api/customers/{id}       -> 200 updated customer, 400 if invalid, 404 if not found
 * DELETE /api/customers/{id}       -> 204 no content, 404 if not found
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

    private final CustomerService service;

    public CustomerRestController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Customer>> getAll(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return ResponseEntity.ok(service.searchByName(name));
        }
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody Customer customer) {
        Customer created = service.create(customer);
        // Location header, e.g. http://localhost:8080/api/customers/4
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable Long id, @Valid @RequestBody Customer customer) {
        return ResponseEntity.ok(service.update(id, customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/statistics")
    public Map<String, Object> getStatistics() {
        return Map.of(
                "totalCustomers", service.count(),
                "contributorStudentId", "73497"
        );
    }

}
