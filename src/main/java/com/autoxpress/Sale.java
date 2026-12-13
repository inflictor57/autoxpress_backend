package com.autoxpress;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.SaleService.SaleRequest;
import com.autoxpress.SaleService.SaleResult;
import com.autoxpress.entity.SaleBalanceView;
import com.autoxpress.entity.SaleEntity;
import com.autoxpress.repository.PaymentRepository;
import com.autoxpress.repository.SaleBalanceRepository;
import com.autoxpress.repository.SaleItemRepository;
import com.autoxpress.repository.SaleRepository;

import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;

/** New Sale (POST), Sales History (GET list) and Receipt (GET one). */
@RestController
@RequestMapping("/api/sales")
public class Sale {

    private static final DateTimeFormatter DATE_AND_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SaleService saleService;
    private final SaleRepository sales;
    private final SaleBalanceRepository saleBalances;
    private final SaleItemRepository saleItems;
    private final PaymentRepository payments;

    public Sale(SaleService saleService, SaleRepository sales, SaleBalanceRepository saleBalances,
                SaleItemRepository saleItems, PaymentRepository payments) {
        this.saleService = saleService;
        this.sales = sales;
        this.saleBalances = saleBalances;
        this.saleItems = saleItems;
        this.payments = payments;
    }

    // One row of the Sales History table
    public record SaleListRow(Integer saleId, String saleDate, String customer, String paymentType,
                              BigDecimal totalAmount, BigDecimal amountPaid, BigDecimal balance) {
    }

    // The receipt: header, lines and payments
    public record ReceiptHeader(Integer saleId, String saleDate, String customer, String customerPhone,
                                String servedBy, String paymentType, BigDecimal totalAmount,
                                BigDecimal amountPaid, BigDecimal balance) {
    }

    public record ReceiptItem(String product, Integer quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    }

    public record Receipt(ReceiptHeader sale, List<ReceiptItem> items, List<Payment.PaymentLine> payments) {
    }

    // No login needed. The body may carry "user_id" (who served the customer); if it is left out
    // the sale is recorded against the first user in the users table.
    @PostMapping
    public SaleResult create(@Valid @RequestBody SaleRequest body) {
        return saleService.createSale(body);
    }

    // Every filter is optional: we only add a condition if the browser sent that filter
    @GetMapping
    @Transactional(readOnly = true)
    public List<SaleListRow> list(
            @RequestParam(name = "date_from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(name = "date_to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(name = "customer_id", required = false) Integer customerId,
            @RequestParam(name = "payment_type", required = false) String paymentType) {

        return saleBalances.findAll(filter(dateFrom, dateTo, customerId, paymentType),
                        Sort.by(Sort.Direction.DESC, "saleId")).stream()
                .map(sb -> new SaleListRow(sb.getSaleId(), sb.getSaleDate().toLocalDate().toString(),
                        sb.getCustomer().getName(), sb.getPaymentType(),
                        sb.getTotalAmount(), sb.getAmountPaid(), sb.getBalance()))
                .toList();
    }

    /**
     * Builds the WHERE part of the query step by step. Only the filters that were sent are added.
     * Also used by the Reports screen (sales per day).
     */
    public static Specification<SaleBalanceView> filter(LocalDate dateFrom, LocalDate dateTo,
                                                        Integer customerId, String paymentType) {
        return (root, query, cb) -> {
            root.fetch("customer"); // load the customer in the same query
            List<Predicate> conditions = new ArrayList<>();
            if (dateFrom != null) {
                conditions.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("saleDate"), dateFrom.atStartOfDay()));
            }
            if (dateTo != null) {
                // up to the end of that day
                conditions.add(cb.lessThan(root.<LocalDateTime>get("saleDate"), dateTo.plusDays(1).atStartOfDay()));
            }
            if (customerId != null) {
                conditions.add(cb.equal(root.get("customer").get("customerId"), customerId));
            }
            if (paymentType != null && !paymentType.isBlank()) {
                conditions.add(cb.equal(root.get("paymentType"), paymentType));
            }
            return cb.and(conditions.toArray(new Predicate[0]));
        };
    }

    // One sale with its lines and payments: the receipt
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public Receipt receipt(@PathVariable("id") int id) {
        SaleEntity sale = sales.findWithDetails(id)
                .orElseThrow(() -> new ApiException(404, "Sale not found."));
        SaleBalanceView balance = saleBalances.findById(id)
                .orElseThrow(() -> new ApiException(404, "Sale not found."));

        ReceiptHeader header = new ReceiptHeader(sale.getSaleId(), sale.getSaleDate().format(DATE_AND_TIME),
                sale.getCustomer().getName(), sale.getCustomer().getPhone(), sale.getServedBy().getFullName(),
                sale.getPaymentType(), sale.getTotalAmount(), balance.getAmountPaid(), balance.getBalance());

        List<ReceiptItem> items = saleItems.findForReceipt(id).stream()
                .map(i -> new ReceiptItem(i.getBatch().getProduct().getName(), i.getQuantity(), i.getUnitPrice(),
                        i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();

        List<Payment.PaymentLine> paymentLines = payments.findForSale(id).stream()
                .map(Payment.PaymentLine::from)
                .toList();

        return new Receipt(header, items, paymentLines);
    }
}
