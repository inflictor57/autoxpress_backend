package com.autoxpress.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.autoxpress.entity.SaleBalanceView;

public interface SaleBalanceRepository extends Repository<SaleBalanceView, Integer>, JpaSpecificationExecutor<SaleBalanceView> {

    Optional<SaleBalanceView> findById(Integer saleId);


    @Query("select sb from SaleBalanceView sb join fetch sb.customer where sb.balance > 0 order by sb.saleDate")
    List<SaleBalanceView> findUnpaid();


    @Query("select sum(sb.balance) from SaleBalanceView sb")
    BigDecimal sumBalances();


    @Query("select c.name, sum(sb.balance) from SaleBalanceView sb join sb.customer c "
            + "where sb.balance > 0 group by c.customerId, c.name order by sum(sb.balance) desc")
    List<Object[]> debtsByCustomer();
}
