package com.autoxpress;

import java.time.LocalDate;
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

import com.autoxpress.entity.ClinicJobEntity;
import com.autoxpress.entity.ClinicServiceEntity;
import com.autoxpress.entity.CustomerEntity;
import com.autoxpress.repository.ClinicJobRepository;
import com.autoxpress.repository.ClinicServiceRepository;
import com.autoxpress.repository.CustomerRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Tire clinic jobs (replaces the tire clinic book). */
@RestController
@RequestMapping("/api/clinic-jobs")
public class Clinic {

    private final ClinicJobRepository jobs;
    private final CustomerRepository customers;
    private final ClinicServiceRepository services;

    public Clinic(ClinicJobRepository jobs, CustomerRepository customers, ClinicServiceRepository services) {
        this.jobs = jobs;
        this.customers = customers;
        this.services = services;
    }

    public record JobRequest(
            @NotNull(message = "Customer is required") Integer customerId,
            @NotNull(message = "Service is required") Integer serviceId,
            @NotBlank(message = "Vehicle registration is required") String vehicleReg,
            @NotNull(message = "Job date is required") LocalDate jobDate,
            @NotBlank(message = "Status is required")
            @Pattern(regexp = "Pending|In progress|Completed", message = "Invalid status") String status) {
    }

    public record JobResponse(Integer jobId, Integer customerId, Integer serviceId, String customer, String service,
                              String vehicleReg, String jobDate, String status) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<JobResponse> list() {
        return jobs.findAllWithDetails().stream()
                .map(j -> new JobResponse(j.getJobId(), j.getCustomer().getCustomerId(), j.getService().getServiceId(),
                        j.getCustomer().getName(), j.getService().getName(), j.getVehicleReg(),
                        j.getJobDate().toString(), j.getStatus()))
                .toList();
    }

    @PostMapping
    @Transactional
    public Map<String, String> create(@Valid @RequestBody JobRequest body) {
        CustomerEntity customer = findCustomer(body.customerId());
        ClinicServiceEntity service = findService(body.serviceId());
        jobs.saveAndFlush(new ClinicJobEntity(customer, service, body.vehicleReg().trim().toUpperCase(),
                body.jobDate(), body.status()));
        return Map.of("message", "Job saved.");
    }

    @PutMapping("/{id}")
    @Transactional
    public Map<String, String> update(@PathVariable("id") int id, @Valid @RequestBody JobRequest body) {
        ClinicJobEntity job = jobs.findById(id)
                .orElseThrow(() -> new ApiException(404, "Job not found."));
        job.setCustomer(findCustomer(body.customerId()));
        job.setService(findService(body.serviceId()));
        job.setVehicleReg(body.vehicleReg().trim().toUpperCase());
        job.setJobDate(body.jobDate());
        job.setStatus(body.status());
        jobs.saveAndFlush(job);
        return Map.of("message", "Job updated.");
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Map<String, String> delete(@PathVariable("id") int id) {
        if (!jobs.existsById(id)) {
            throw new ApiException(404, "Job not found.");
        }
        jobs.deleteById(id);
        jobs.flush();
        return Map.of("message", "Job deleted.");
    }

    private CustomerEntity findCustomer(Integer customerId) {
        return customers.findById(customerId)
                .orElseThrow(() -> new ApiException(400, "Customer not found."));
    }

    private ClinicServiceEntity findService(Integer serviceId) {
        return services.findById(serviceId)
                .orElseThrow(() -> new ApiException(400, "Service not found."));
    }
}
