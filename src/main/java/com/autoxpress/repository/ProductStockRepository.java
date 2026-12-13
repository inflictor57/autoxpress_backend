package com.autoxpress.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import com.autoxpress.entity.ProductStockView;

/** Read-only access to the v_product_stock view (total quantity left per product). */
public interface ProductStockRepository extends Repository<ProductStockView, Integer> {

    List<ProductStockView> findAllByOrderByNameAsc();

    long countByQtyRemainingLessThan(Long level);

    List<ProductStockView> findByQtyRemainingLessThanOrderByQtyRemainingAscNameAsc(Long level);
}
