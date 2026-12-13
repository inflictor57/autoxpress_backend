package com.autoxpress.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autoxpress.entity.SaleEntity;

import jakarta.persistence.LockModeType;

public interface SaleRepository extends JpaRepository<SaleEntity, Integer> {

    // Locks the sale row so two payments at the same moment cannot both pass the balance check
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SaleEntity s where s.saleId = :id")
    Optional<SaleEntity> findByIdForUpdate(@Param("id") Integer id);

    // Receipt: the sale with its customer and the staff member who served it
    @Query("select s from SaleEntity s join fetch s.customer join fetch s.servedBy where s.saleId = :id")
    Optional<SaleEntity> findWithDetails(@Param("id") Integer id);

    // Dashboard: the 5 newest sales
    List<SaleEntity> findTop5ByOrderBySaleIdDesc();

    // Dashboard: sales made from "from" (inclusive) up to "to" (exclusive)
    long countBySaleDateGreaterThanEqualAndSaleDateLessThan(LocalDateTime from, LocalDateTime to);

    // Returns null when there are no sales in the range
    @Query("select sum(s.totalAmount) from SaleEntity s where s.saleDate >= :rangeStart and s.saleDate < :rangeEnd")
    BigDecimal sumTotalBetween(@Param("rangeStart") LocalDateTime rangeStart, @Param("rangeEnd") LocalDateTime rangeEnd);
}
