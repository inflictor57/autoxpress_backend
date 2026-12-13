package com.autoxpress.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.autoxpress.entity.SaleBalanceView;

/**
 * Read-only access to the v_sale_balance view. It extends the plain "Repository" (not JpaRepository)
 * so there is no save() or delete(): a view cannot be changed.
 * JpaSpecificationExecutor lets Sales History build its optional filters step by step.
 */
public interface SaleBalanceRepository extends Repository<SaleBalanceView, Integer>, JpaSpecificationExecutor<SaleBalanceView> {

    Optional<SaleBalanceView> findById(Integer saleId);

    // Deferred Payments: sales that still have a balance, oldest first
    @Query("select sb from SaleBalanceView sb join fetch sb.customer where sb.balance > 0 order by sb.saleDate")
    List<SaleBalanceView> findUnpaid();

    // Dashboard: everything still owed. Returns null when there are no sales.
    @Query("select sum(sb.balance) from SaleBalanceView sb")
    BigDecimal sumBalances();

    // Reports: who owes money. Each row is { customer name, total balance }, biggest debt first.
    @Query("select c.name, sum(sb.balance) from SaleBalanceView sb join sb.customer c "
            + "where sb.balance > 0 group by c.customerId, c.name order by sum(sb.balance) desc")
    List<Object[]> debtsByCustomer();
}
