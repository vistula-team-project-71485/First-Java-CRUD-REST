package pl.vistula.crud.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.vistula.crud.model.Customer;
import pl.vistula.crud.service.CustomerService;

/**
 * Graphical interface (HTML pages, Thymeleaf templates in src/main/resources/templates).
 * It uses the same CustomerService as the REST API -> same data.
 */
@Controller
public class CustomerWebController {

    private final CustomerService service;

    public CustomerWebController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/customers";
    }

    @GetMapping("/customers")
    public String list(@RequestParam(required = false) String name, Model model) {
        if (name != null && !name.isBlank()) {
            model.addAttribute("customers", service.searchByName(name));
        } else {
            model.addAttribute("customers", service.findAll());
        }
        model.addAttribute("name", name);
        return "customers"; // -> templates/customers.html
    }

    @GetMapping("/customers/new")
    public String createForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "customer-form";
    }

    @GetMapping("/customers/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", service.findById(id));
        return "customer-form";
    }

    @PostMapping("/customers/save")
    public String save(@Valid @ModelAttribute("customer") Customer customer, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "customer-form"; // show the form again with error messages
        }
        if (customer.getId() == null) {
            service.create(customer);
        } else {
            service.update(customer.getId(), customer);
        }
        return "redirect:/customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/customers";
    }
}
