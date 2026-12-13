package com.autoxpress;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autoxpress.entity.PaymentEntity;
import com.autoxpress.entity.SaleEntity;
import com.autoxpress.repository.PaymentRepository;
import com.autoxpress.repository.SaleRepository;

/** Records an installment payment against a sale, making sure it never exceeds the balance. */
@Service
public class PaymentService {

    private final SaleRepository sales;
    private final PaymentRepository payments;

    public PaymentService(SaleRepository sales, PaymentRepository payments) {
        this.sales = sales;
        this.payments = payments;
    }

    @Transactional
    public void addPayment(int saleId, LocalDate paymentDate, BigDecimal amount) {
        // Lock the sale row so two payments at the same moment cannot both pass the check
        SaleEntity sale = sales.findByIdForUpdate(saleId)
                .orElseThrow(() -> new ApiException(404, "Sale " + saleId + " was not found."));

        BigDecimal alreadyPaid = payments.sumForSale(saleId);
        if (alreadyPaid == null) {
            alreadyPaid = BigDecimal.ZERO; // nothing paid yet
        }
        BigDecimal balance = sale.getTotalAmount().subtract(alreadyPaid);

        if (amount.compareTo(balance) > 0) {
            throw new ApiException(400, "This payment is more than the balance (UGX "
                    + balance.stripTrailingZeros().toPlainString() + ").");
        }

        payments.saveAndFlush(new PaymentEntity(sale, paymentDate, amount));
    }
}
