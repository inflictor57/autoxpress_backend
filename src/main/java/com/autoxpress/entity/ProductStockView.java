package com.autoxpress.entity;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Maps the database VIEW "v_product_stock": the total quantity left per product across all its batches.
 * Read only.
 */
@Entity
@Immutable
@Table(name = "v_product_stock")
public class ProductStockView {

    @Id
    @Column(name = "product_id")
    private Integer productId;

    @Column(name = "name")
    private String name;

    @Column(name = "qty_remaining")
    private Long qtyRemaining;

    protected ProductStockView() {
    }

    public Integer getProductId() { return productId; }
    public String getName() { return name; }
    public Long getQtyRemaining() { return qtyRemaining; }
}
