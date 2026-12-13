package com.autoxpress;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autoxpress.entity.CustomerEntity;
import com.autoxpress.entity.PaymentEntity;
import com.autoxpress.entity.SaleEntity;
import com.autoxpress.entity.SaleItemEntity;
import com.autoxpress.entity.StockBatchEntity;
import com.autoxpress.entity.UserEntity;
import com.autoxpress.repository.CustomerRepository;
import com.autoxpress.repository.PaymentRepository;
import com.autoxpress.repository.SaleItemRepository;
import com.autoxpress.repository.SaleRepository;
import com.autoxpress.repository.StockBatchRepository;
import com.autoxpress.repository.UserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * The most important logic in the system: saving a sale.
 * A sale touches several tables (sale, sale_item, stock_batch, payment).
 * @Transactional means ALL of those changes succeed together, or NONE of them are saved.
 */
@Service
public class SaleService {

    private final StockBatchRepository batches;
    private final CustomerRepository customers;
    private final UserRepository users;
    private final SaleRepository sales;
    private final SaleItemRepository saleItems;
    private final PaymentRepository payments;

    public SaleService(StockBatchRepository batches, CustomerRepository customers, UserRepository users,
                       SaleRepository sales, SaleItemRepository saleItems, PaymentRepository payments) {
        this.batches = batches;
        this.customers = customers;
        this.users = users;
        this.sales = sales;
        this.saleItems = saleItems;
        this.payments = payments;
    }

    public record SaleItemRequest(
            @NotNull(message = "Batch is required") Integer batchId,
            @NotNull(message = "Quantity is required") @Positive(message = "Quantity must be at least 1") Integer quantity) {
    }

    public record SaleRequest(
            Integer userId, // optional: who served the customer. Defaults to the first user.
            @NotNull(message = "Customer is required") Integer customerId,
            @NotBlank(message = "Payment type is required")
            @Pattern(regexp = "Cash|Deferred", message = "Payment type must be Cash or Deferred") String paymentType,
            @PositiveOrZero(message = "Amount paid cannot be negative") BigDecimal amountPaidNow,
            @NotEmpty(message = "Add at least one item to the sale") List<@Valid SaleItemRequest> items) {
    }

    // What the browser gets back: { "sale_id": 12, "total_amount": 150000.00 }
    public record SaleResult(Integer saleId, BigDecimal totalAmount) {
    }

    @Transactional
    public SaleResult createSale(SaleRequest request) {

        UserEntity servedBy = resolveUser(request.userId());
        CustomerEntity customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ApiException(404, "Customer " + request.customerId() + " was not found."));

        // 1. If the same batch was added twice, combine the quantities
        Map<Integer, Integer> wanted = new LinkedHashMap<>();
        for (SaleItemRequest item : request.items()) {
            wanted.merge(item.batchId(), item.quantity(), Integer::sum);
        }

        // 2. For each batch: lock the row, check there is enough stock, and read the resale price.
        //    The price comes from the database, never from the browser, so it cannot be tampered with.
        Map<Integer, StockBatchEntity> lockedBatches = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entry : wanted.entrySet()) {
            int batchId = entry.getKey();
            int quantity = entry.getValue();

            StockBatchEntity batch = batches.findByIdForUpdate(batchId) // SELECT ... FOR UPDATE
                    .orElseThrow(() -> new ApiException(404, "Stock batch " + batchId + " was not found."));
            int available = batch.getQtyRemaining();

            if (quantity > available) {
                throw new ApiException(400, "Not enough stock in batch " + batchId + ": only " + available + " left.");
            }
            lockedBatches.put(batchId, batch);
            total = total.add(batch.getResalePrice().multiply(BigDecimal.valueOf(quantity)));
        }


        BigDecimal paidNow;
        if ("Cash".equals(request.paymentType())) {
            paidNow = total;
        } else {
            paidNow = request.amountPaidNow() == null ? BigDecimal.ZERO : request.amountPaidNow();
            if (paidNow.compareTo(total) > 0) {
                throw new ApiException(400, "The deposit cannot be more than the sale total.");
            }
        }

        SaleEntity sale = sales.save(new SaleEntity(customer, servedBy,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), request.paymentType(), total));

        for (Map.Entry<Integer, Integer> entry : wanted.entrySet()) {
            StockBatchEntity batch = lockedBatches.get(entry.getKey());
            int quantity = entry.getValue();
            saleItems.save(new SaleItemEntity(sale, batch, quantity, batch.getResalePrice()));
            batch.setQtyRemaining(batch.getQtyRemaining() - quantity);
        }

        if (paidNow.signum() > 0) {
            payments.save(new PaymentEntity(sale, LocalDate.now(), paidNow));
        }

        return new SaleResult(sale.getSaleId(), total);
    }

    private UserEntity resolveUser(Integer requested) {
        if (requested != null) {
            return users.findById(requested)
                    .orElseThrow(() -> new ApiException(400, "User " + requested + " does not exist."));
        }
        return users.findFirstByOrderByUserIdAsc()
                .orElseThrow(() -> new ApiException(400, "There are no users in the database to record the sale against."));
    }
}
