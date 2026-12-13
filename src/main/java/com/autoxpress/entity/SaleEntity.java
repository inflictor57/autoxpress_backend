package com.autoxpress.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One row of the "sale" table: the receipt header. Its lines are SaleItemEntity rows. */
@Entity
@Table(name = "sale")
public class SaleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sale_id")
    private Integer saleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    // The staff member who served the customer (column user_id)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity servedBy;

    @Column(name = "sale_date", nullable = false)
    private LocalDateTime saleDate;

    @Column(name = "payment_type", nullable = false) // 'Cash' or 'Deferred'
    private String paymentType;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    protected SaleEntity() {
    }

    public SaleEntity(CustomerEntity customer, UserEntity servedBy, LocalDateTime saleDate,
                      String paymentType, BigDecimal totalAmount) {
        this.customer = customer;
        this.servedBy = servedBy;
        this.saleDate = saleDate;
        this.paymentType = paymentType;
        this.totalAmount = totalAmount;
    }

    public Integer getSaleId() { return saleId; }
    public CustomerEntity getCustomer() { return customer; }
    public UserEntity getServedBy() { return servedBy; }
    public LocalDateTime getSaleDate() { return saleDate; }
    public String getPaymentType() { return paymentType; }
    public BigDecimal getTotalAmount() { return totalAmount; }
}
