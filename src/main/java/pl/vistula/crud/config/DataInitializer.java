package pl.vistula.crud.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.vistula.crud.model.Customer;
import pl.vistula.crud.repository.CustomerRepository;

/**
 * Inserts sample customers on the first start (only when the table is empty).
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner loadSampleData(CustomerRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Customer("John", "Smith", "john.smith@example.com"));
                repository.save(new Customer("Anna", "Kowalska", "anna.kowalska@example.com"));
                repository.save(new Customer("Piotr", "Johnson", "piotr.johnson@example.com"));
            }
        };
    }
}
