package com.autoxpress.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autoxpress.entity.SaleItemEntity;

public interface SaleItemRepository extends JpaRepository<SaleItemEntity, Integer> {

    // The lines of one receipt, with the product name loaded in the same query
    @Query("select i from SaleItemEntity i join fetch i.batch b join fetch b.product "
            + "where i.sale.saleId = :saleId order by i.saleItemId")
    List<SaleItemEntity> findForReceipt(@Param("saleId") Integer saleId);
}
