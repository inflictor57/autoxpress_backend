package com.autoxpress;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.repository.ProductStockRepository;
import com.autoxpress.repository.SaleBalanceRepository;
import com.autoxpress.repository.SaleRepository;

/** Everything the Dashboard shows, in one call. */
@RestController
@RequestMapping("/api/dashboard")
public class Dashboard {

    // A product is "low stock" when fewer than this many units are left in total
    private static final long LOW_STOCK_LEVEL = 10;

    private final SaleRepository sales;
    private final SaleBalanceRepository saleBalances;
    private final ProductStockRepository stock;

    public Dashboard(SaleRepository sales, SaleBalanceRepository saleBalances, ProductStockRepository stock) {
        this.sales = sales;
        this.saleBalances = saleBalances;
        this.stock = stock;
    }

    public record RecentSale(Integer saleId, String saleDate, String customer, String paymentType, BigDecimal totalAmount) {
    }

    public record LowStockItem(String product, Long qtyRemaining) {
    }

    public record DashboardResponse(BigDecimal totalSalesToday, long salesCountToday, long lowStockCount,
                                    BigDecimal outstandingBalances, List<RecentSale> recentSales,
                                    List<LowStockItem> lowStock) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime startOfTomorrow = startOfToday.plusDays(1);

        BigDecimal totalSalesToday = sales.sumTotalBetween(startOfToday, startOfTomorrow);
        long salesCountToday = sales.countBySaleDateGreaterThanEqualAndSaleDateLessThan(startOfToday, startOfTomorrow);
        long lowStockCount = stock.countByQtyRemainingLessThan(LOW_STOCK_LEVEL);
        BigDecimal outstanding = saleBalances.sumBalances();

        List<RecentSale> recentSales = sales.findTop5ByOrderBySaleIdDesc().stream()
                .map(s -> new RecentSale(s.getSaleId(), s.getSaleDate().toLocalDate().toString(),
                        s.getCustomer().getName(), s.getPaymentType(), s.getTotalAmount()))
                .toList();

        List<LowStockItem> lowStock = stock.findByQtyRemainingLessThanOrderByQtyRemainingAscNameAsc(LOW_STOCK_LEVEL).stream()
                .map(p -> new LowStockItem(p.getName(), p.getQtyRemaining()))
                .toList();

        return new DashboardResponse(
                totalSalesToday == null ? BigDecimal.ZERO : totalSalesToday, // no sales today: the sum is null
                salesCountToday,
                lowStockCount,
                outstanding == null ? BigDecimal.ZERO : outstanding,
                recentSales,
                lowStock);
    }
}
