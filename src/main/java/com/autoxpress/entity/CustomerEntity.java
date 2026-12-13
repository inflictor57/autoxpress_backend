package com.autoxpress.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row of the "customer" table: an individual or an organization. */
@Entity
@Table(name = "customer")
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "customer_type", nullable = false) // 'Individual' or 'Organization'
    private String customerType;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    protected CustomerEntity() {
    }

    public CustomerEntity(String name, String customerType, String phone) {
        this.name = name;
        this.customerType = customerType;
        this.phone = phone;
    }

    public Integer getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getCustomerType() { return customerType; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }
    public void setPhone(String phone) { this.phone = phone; }
}
