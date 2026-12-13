package com.autoxpress;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.entity.ClinicServiceEntity;
import com.autoxpress.repository.ClinicServiceRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ClinicServiceRepository services;

    public ServiceController(ClinicServiceRepository services) {
        this.services = services;
    }

    public record ServiceRequest(
            @NotBlank(message = "Service name is required") String name,
            @NotNull(message = "Price is required") @PositiveOrZero(message = "Price cannot be negative") BigDecimal price) {
    }

    public record ServiceResponse(Integer serviceId, String name, BigDecimal price) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ServiceResponse> list() {
        return services.findAllByOrderByNameAsc().stream()
                .map(s -> new ServiceResponse(s.getServiceId(), s.getName(), s.getPrice()))
                .toList();
    }

    @PostMapping
    @Transactional
    public Map<String, String> create(@Valid @RequestBody ServiceRequest body) {
        services.saveAndFlush(new ClinicServiceEntity(body.name().trim(), body.price()));
        return Map.of("message", "Service saved.");
    }
}
