package com.autoxpress.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One row of the "product" table: the kind of item the shop sells. */
@Entity
@Table(name = "product")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer productId;

    // Many products belong to one category. LAZY = the category row is only loaded when we ask for it.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "brand", nullable = false, length = 60)
    private String brand;

    @Column(name = "item_condition", nullable = false) // 'New' or 'Used'
    private String itemCondition;

    protected ProductEntity() {
    }

    public ProductEntity(CategoryEntity category, String name, String brand, String itemCondition) {
        this.category = category;
        this.name = name;
        this.brand = brand;
        this.itemCondition = itemCondition;
    }

    public Integer getProductId() { return productId; }
    public CategoryEntity getCategory() { return category; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public String getItemCondition() { return itemCondition; }

    public void setCategory(CategoryEntity category) { this.category = category; }
    public void setName(String name) { this.name = name; }
    public void setBrand(String brand) { this.brand = brand; }
    public void setItemCondition(String itemCondition) { this.itemCondition = itemCondition; }
}
