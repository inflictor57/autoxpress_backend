package com.autoxpress;

import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.entity.CustomerEntity;
import com.autoxpress.repository.CustomerRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Customers screen: individuals and organizations. */
@RestController
@RequestMapping("/api/customers")
public class Customer {

    private final CustomerRepository customers;

    public Customer(CustomerRepository customers) {
        this.customers = customers;
    }

    public record CustomerRequest(
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Customer type is required")
            @Pattern(regexp = "Individual|Organization", message = "Type must be Individual or Organization") String customerType,
            @NotBlank(message = "Phone is required") String phone) {
    }

    public record CustomerResponse(Integer customerId, String name, String customerType, String phone) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<CustomerResponse> list(@RequestParam(name = "search", required = false) String search) {
        String like = "%" + (search == null ? "" : search.trim()) + "%";
        return customers.search(like).stream()
                .map(c -> new CustomerResponse(c.getCustomerId(), c.getName(), c.getCustomerType(), c.getPhone()))
                .toList();
    }

    @PostMapping
    @Transactional
    public Map<String, String> create(@Valid @RequestBody CustomerRequest body) {
        customers.saveAndFlush(new CustomerEntity(body.name().trim(), body.customerType(), body.phone().trim()));
        return Map.of("message", "Customer saved.");
    }

    @PutMapping("/{id}")
    @Transactional
    public Map<String, String> update(@PathVariable("id") int id, @Valid @RequestBody CustomerRequest body) {
        CustomerEntity customer = customers.findById(id)
                .orElseThrow(() -> new ApiException(404, "Customer not found."));
        customer.setName(body.name().trim());
        customer.setCustomerType(body.customerType());
        customer.setPhone(body.phone().trim());
        customers.saveAndFlush(customer);
        return Map.of("message", "Customer updated.");
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Map<String, String> delete(@PathVariable("id") int id) {
        if (!customers.existsById(id)) {
            throw new ApiException(404, "Customer not found.");
        }
        customers.deleteById(id);
        customers.flush(); // run the DELETE now, so "still in use" errors are reported to the browser
        return Map.of("message", "Customer deleted.");
    }
}
