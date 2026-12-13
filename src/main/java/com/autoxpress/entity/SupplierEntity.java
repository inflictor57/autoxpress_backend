package com.autoxpress.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row of the "supplier" table: who the shop imports from. */
@Entity
@Table(name = "supplier")
public class SupplierEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supplier_id")
    private Integer supplierId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "country", nullable = false) // Italy, Germany, Japan, Kenya, China or Other
    private String country;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    protected SupplierEntity() {
    }

    public SupplierEntity(String name, String country, String phone) {
        this.name = name;
        this.country = country;
        this.phone = phone;
    }

    public Integer getSupplierId() { return supplierId; }
    public String getName() { return name; }
    public String getCountry() { return country; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setCountry(String country) { this.country = country; }
    public void setPhone(String phone) { this.phone = phone; }
}
