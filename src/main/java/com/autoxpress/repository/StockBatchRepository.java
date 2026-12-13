package com.autoxpress.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autoxpress.entity.StockBatchEntity;

import jakarta.persistence.LockModeType;

public interface StockBatchRepository extends JpaRepository<StockBatchEntity, Integer> {

    // Stock Batches screen: newest first, with product and supplier loaded in the same query
    @Query("select b from StockBatchEntity b join fetch b.product join fetch b.supplier "
            + "order by b.dateReceived desc, b.batchId desc")
    List<StockBatchEntity> findAllWithDetails();

    // Batches that still have stock: these fill the dropdown on the New Sale screen
    @Query("select b from StockBatchEntity b join fetch b.product p "
            + "where b.qtyRemaining > 0 order by p.name, b.dateReceived")
    List<StockBatchEntity> findAvailable();

    // SELECT ... FOR UPDATE: locks the row until the sale is saved, so two sales cannot sell the same stock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from StockBatchEntity b where b.batchId = :id")
    Optional<StockBatchEntity> findByIdForUpdate(@Param("id") Integer id);
}
