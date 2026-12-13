package com.autoxpress.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One row of the "clinic_job" table: a tire clinic job. */
@Entity
@Table(name = "clinic_job")
public class ClinicJobEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id")
    private Integer jobId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ClinicServiceEntity service;

    @Column(name = "vehicle_reg", nullable = false, length = 20)
    private String vehicleReg;

    @Column(name = "job_date", nullable = false)
    private LocalDate jobDate;

    @Column(name = "status", nullable = false) // 'Pending', 'In progress' or 'Completed'
    private String status;

    protected ClinicJobEntity() {
    }

    public ClinicJobEntity(CustomerEntity customer, ClinicServiceEntity service, String vehicleReg,
                           LocalDate jobDate, String status) {
        this.customer = customer;
        this.service = service;
        this.vehicleReg = vehicleReg;
        this.jobDate = jobDate;
        this.status = status;
    }

    public Integer getJobId() { return jobId; }
    public CustomerEntity getCustomer() { return customer; }
    public ClinicServiceEntity getService() { return service; }
    public String getVehicleReg() { return vehicleReg; }
    public LocalDate getJobDate() { return jobDate; }
    public String getStatus() { return status; }

    public void setCustomer(CustomerEntity customer) { this.customer = customer; }
    public void setService(ClinicServiceEntity service) { this.service = service; }
    public void setVehicleReg(String vehicleReg) { this.vehicleReg = vehicleReg; }
    public void setJobDate(LocalDate jobDate) { this.jobDate = jobDate; }
    public void setStatus(String status) { this.status = status; }
}
