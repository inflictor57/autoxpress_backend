package com.autoxpress;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.entity.ClinicJobEntity;
import com.autoxpress.entity.SaleBalanceView;
import com.autoxpress.repository.ClinicJobRepository;
import com.autoxpress.repository.ProductStockRepository;
import com.autoxpress.repository.SaleBalanceRepository;

/** Reports screen: four small reports. Open to everyone (no login needed). */
@RestController
@RequestMapping("/api/reports")
public class Report {

    // Used when the browser sent no start or end date: wide enough to include everything
    private static final LocalDate EARLIEST = LocalDate.of(1000, 1, 1);
    private static final LocalDate LATEST = LocalDate.of(9999, 12, 31);

    private final ProductStockRepository stock;
    private final SaleBalanceRepository saleBalances;
    private final ClinicJobRepository clinicJobs;

    public Report(ProductStockRepository stock, SaleBalanceRepository saleBalances, ClinicJobRepository clinicJobs) {
        this.stock = stock;
        this.saleBalances = saleBalances;
        this.clinicJobs = clinicJobs;
    }

    public record StockLevel(String product, Long qtyRemaining) {
    }

    public record SalesDay(String date, BigDecimal totalSales) {
    }

    public record Debt(String customer, BigDecimal balance) {
    }

    public record ClinicDay(String date, BigDecimal total) {
    }

    public record ReportResponse(List<StockLevel> stockLevels, List<SalesDay> salesSummary,
                                 List<Debt> outstandingDebts, List<ClinicDay> clinicIncome) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ReportResponse reports(
            @RequestParam(name = "date_from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(name = "date_to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {

        // 1. Stock levels: right now, so no date filter
        List<StockLevel> stockLevels = stock.findAllByOrderByNameAsc().stream()
                .map(p -> new StockLevel(p.getName(), p.getQtyRemaining()))
                .toList();

        // 2. Sales per day inside the chosen dates (newest day first)
        Map<LocalDate, BigDecimal> salesPerDay = new TreeMap<>(Comparator.reverseOrder());
        for (SaleBalanceView sale : saleBalances.findAll(Sale.filter(dateFrom, dateTo, null, null))) {
            salesPerDay.merge(sale.getSaleDate().toLocalDate(), sale.getTotalAmount(), BigDecimal::add);
        }
        List<SalesDay> salesSummary = salesPerDay.entrySet().stream()
                .map(e -> new SalesDay(e.getKey().toString(), e.getValue()))
                .toList();

        // 3. Who owes money right now: no date filter. Each row is { customer name, total balance }.
        List<Debt> debts = saleBalances.debtsByCustomer().stream()
                .map(row -> new Debt((String) row[0], (BigDecimal) row[1]))
                .toList();

        // 4. Tire clinic income per day: completed jobs, priced from the service price list
        Map<LocalDate, BigDecimal> clinicPerDay = new TreeMap<>(Comparator.reverseOrder());
        List<ClinicJobEntity> completed = clinicJobs.findCompletedBetween(
                dateFrom == null ? EARLIEST : dateFrom, dateTo == null ? LATEST : dateTo);
        for (ClinicJobEntity job : completed) {
            clinicPerDay.merge(job.getJobDate(), job.getService().getPrice(), BigDecimal::add);
        }
        List<ClinicDay> clinicIncome = clinicPerDay.entrySet().stream()
                .map(e -> new ClinicDay(e.getKey().toString(), e.getValue()))
                .toList();

        return new ReportResponse(stockLevels, salesSummary, debts, clinicIncome);
    }
}
