package com.autoxpress.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autoxpress.entity.PaymentEntity;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Integer> {

    @Query("select p from PaymentEntity p where p.sale.saleId = :saleId order by p.paymentDate, p.paymentId")
    List<PaymentEntity> findForSale(@Param("saleId") Integer saleId);

    // Returns null when nothing has been paid yet
    @Query("select sum(p.amount) from PaymentEntity p where p.sale.saleId = :saleId")
    BigDecimal sumForSale(@Param("saleId") Integer saleId);
}
