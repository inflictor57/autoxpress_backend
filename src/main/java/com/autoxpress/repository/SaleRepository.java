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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SaleEntity s where s.saleId = :id")
    Optional<SaleEntity> findByIdForUpdate(@Param("id") Integer id);

    @Query("select s from SaleEntity s join fetch s.customer join fetch s.servedBy where s.saleId = :id")
    Optional<SaleEntity> findWithDetails(@Param("id") Integer id);

    List<SaleEntity> findTop5ByOrderBySaleIdDesc();

    long countBySaleDateGreaterThanEqualAndSaleDateLessThan(LocalDateTime from, LocalDateTime to);

    @Query("select sum(s.totalAmount) from SaleEntity s where s.saleDate >= :rangeStart and s.saleDate < :rangeEnd")
    BigDecimal sumTotalBetween(@Param("rangeStart") LocalDateTime rangeStart, @Param("rangeEnd") LocalDateTime rangeEnd);
}
