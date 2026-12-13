package com.autoxpress;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.entity.PaymentEntity;
import com.autoxpress.repository.PaymentRepository;
import com.autoxpress.repository.SaleBalanceRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Deferred Payments screen: who still owes money, and recording installments. */
@RestController
public class Payment {

    private final SaleBalanceRepository saleBalances;
    private final PaymentRepository payments;
    private final PaymentService paymentService;

    public Payment(SaleBalanceRepository saleBalances, PaymentRepository payments, PaymentService paymentService) {
        this.saleBalances = saleBalances;
        this.payments = payments;
        this.paymentService = paymentService;
    }

    public record PaymentRequest(
            @NotNull(message = "Choose a sale first") Integer saleId,
            @NotNull(message = "Payment date is required") LocalDate paymentDate,
            @NotNull(message = "Amount is required") @Positive(message = "Amount must be more than 0") BigDecimal amount) {
    }

    // One unpaid sale on the Deferred Payments screen
    public record DeferredResponse(Integer saleId, String customer, BigDecimal totalAmount,
                                   BigDecimal amountPaid, BigDecimal balance) {
    }

    // One payment line (also used by the receipt in Sale.java)
    public record PaymentLine(String paymentDate, BigDecimal amount) {
        static PaymentLine from(PaymentEntity p) {
            return new PaymentLine(p.getPaymentDate().toString(), p.getAmount());
        }
    }

    // Sales that still have a balance
    @GetMapping("/api/deferred")
    @Transactional(readOnly = true)
    public List<DeferredResponse> unpaidSales() {
        return saleBalances.findUnpaid().stream()
                .map(sb -> new DeferredResponse(sb.getSaleId(), sb.getCustomer().getName(),
                        sb.getTotalAmount(), sb.getAmountPaid(), sb.getBalance()))
                .toList();
    }

    @GetMapping("/api/sales/{id}/payments")
    @Transactional(readOnly = true)
    public List<PaymentLine> history(@PathVariable("id") int saleId) {
        return payments.findForSale(saleId).stream().map(PaymentLine::from).toList();
    }

    @PostMapping("/api/payments")
    public Map<String, String> create(@Valid @RequestBody PaymentRequest body) {
        paymentService.addPayment(body.saleId(), body.paymentDate(), body.amount());
        return Map.of("message", "Payment saved.");
    }
}
