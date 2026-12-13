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
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.entity.SupplierEntity;
import com.autoxpress.repository.SupplierRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@RestController
@RequestMapping("/api/suppliers")
public class Supplier {

    private final SupplierRepository suppliers;

    public Supplier(SupplierRepository suppliers) {
        this.suppliers = suppliers;
    }

    public record SupplierRequest(
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Country is required")
            @Pattern(regexp = "Italy|Germany|Japan|Kenya|China|Other", message = "Choose a valid country") String country,
            @NotBlank(message = "Phone is required") String phone) {
    }

    public record SupplierResponse(Integer supplierId, String name, String country, String phone) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<SupplierResponse> list() {
        return suppliers.findAllByOrderBySupplierIdAsc().stream()
                .map(s -> new SupplierResponse(s.getSupplierId(), s.getName(), s.getCountry(), s.getPhone()))
                .toList();
    }

    @PostMapping
    @Transactional
    public Map<String, String> create(@Valid @RequestBody SupplierRequest body) {
        suppliers.saveAndFlush(new SupplierEntity(body.name().trim(), body.country(), body.phone().trim()));
        return Map.of("message", "Supplier saved.");
    }

    @PutMapping("/{id}")
    @Transactional
    public Map<String, String> update(@PathVariable("id") int id, @Valid @RequestBody SupplierRequest body) {
        SupplierEntity supplier = suppliers.findById(id)
                .orElseThrow(() -> new ApiException(404, "Supplier not found."));
        supplier.setName(body.name().trim());
        supplier.setCountry(body.country());
        supplier.setPhone(body.phone().trim());
        suppliers.saveAndFlush(supplier);
        return Map.of("message", "Supplier updated.");
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Map<String, String> delete(@PathVariable("id") int id) {
        if (!suppliers.existsById(id)) {
            throw new ApiException(404, "Supplier not found.");
        }
        suppliers.deleteById(id);
        suppliers.flush();
        return Map.of("message", "Supplier deleted.");
    }
}
