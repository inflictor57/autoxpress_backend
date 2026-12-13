package com.autoxpress.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Maps the database VIEW "v_sale_balance": every sale with how much has been paid and what is still owed.
 * The balance is calculated by the database, never stored. @Immutable = read only, never inserted or updated.
 */
@Entity
@Immutable
@Table(name = "v_sale_balance")
public class SaleBalanceView {

    @Id
    @Column(name = "sale_id")
    private Integer saleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private CustomerEntity customer;

    @Column(name = "sale_date")
    private LocalDateTime saleDate;

    @Column(name = "payment_type")
    private String paymentType;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @Column(name = "amount_paid")
    private BigDecimal amountPaid;

    @Column(name = "balance")
    private BigDecimal balance;

    protected SaleBalanceView() {
    }

    public Integer getSaleId() { return saleId; }
    public CustomerEntity getCustomer() { return customer; }
    public LocalDateTime getSaleDate() { return saleDate; }
    public String getPaymentType() { return paymentType; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public BigDecimal getBalance() { return balance; }
}
