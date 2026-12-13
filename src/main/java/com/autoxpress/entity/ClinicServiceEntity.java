package com.autoxpress.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row of the "clinic_service" table: the tire clinic's price list. */
@Entity
@Table(name = "clinic_service")
public class ClinicServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_id")
    private Integer serviceId;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    protected ClinicServiceEntity() {
    }

    public ClinicServiceEntity(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    public Integer getServiceId() { return serviceId; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
}
