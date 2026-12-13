package com.autoxpress.entity;

import java.math.BigDecimal;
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

/** One row of the "stock_batch" table: one delivery of a product. */
@Entity
@Table(name = "stock_batch")
public class StockBatchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "batch_id")
    private Integer batchId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private SupplierEntity supplier;

    @Column(name = "date_received", nullable = false)
    private LocalDate dateReceived;

    @Column(name = "qty_received", nullable = false)
    private Integer qtyReceived;

    @Column(name = "qty_remaining", nullable = false)
    private Integer qtyRemaining;

    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "resale_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal resalePrice;

    protected StockBatchEntity() {
    }

    /** A new batch starts with qty_remaining = qty_received. */
    public StockBatchEntity(ProductEntity product, SupplierEntity supplier, LocalDate dateReceived,
                            Integer qtyReceived, BigDecimal unitCost, BigDecimal resalePrice) {
        this.product = product;
        this.supplier = supplier;
        this.dateReceived = dateReceived;
        this.qtyReceived = qtyReceived;
        this.qtyRemaining = qtyReceived;
        this.unitCost = unitCost;
        this.resalePrice = resalePrice;
    }

    public Integer getBatchId() { return batchId; }
    public ProductEntity getProduct() { return product; }
    public SupplierEntity getSupplier() { return supplier; }
    public LocalDate getDateReceived() { return dateReceived; }
    public Integer getQtyReceived() { return qtyReceived; }
    public Integer getQtyRemaining() { return qtyRemaining; }
    public BigDecimal getUnitCost() { return unitCost; }
    public BigDecimal getResalePrice() { return resalePrice; }

    public void setQtyRemaining(Integer qtyRemaining) { this.qtyRemaining = qtyRemaining; }
}
