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

    @Query("select b from StockBatchEntity b join fetch b.product join fetch b.supplier "
            + "order by b.dateReceived desc, b.batchId desc")
    List<StockBatchEntity> findAllWithDetails();

    @Query("select b from StockBatchEntity b join fetch b.product p "
            + "where b.qtyRemaining > 0 order by p.name, b.dateReceived")
    List<StockBatchEntity> findAvailable();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from StockBatchEntity b where b.batchId = :id")
    Optional<StockBatchEntity> findByIdForUpdate(@Param("id") Integer id);
}
