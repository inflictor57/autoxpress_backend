package com.autoxpress.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One row of the "sale_item" table: a line on a receipt (which batch, how many, at what price). */
@Entity
@Table(name = "sale_item")
public class SaleItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sale_item_id")
    private Integer saleItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private SaleEntity sale;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private StockBatchEntity batch;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    protected SaleItemEntity() {
    }

    public SaleItemEntity(SaleEntity sale, StockBatchEntity batch, Integer quantity, BigDecimal unitPrice) {
        this.sale = sale;
        this.batch = batch;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Integer getSaleItemId() { return saleItemId; }
    public SaleEntity getSale() { return sale; }
    public StockBatchEntity getBatch() { return batch; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
}
