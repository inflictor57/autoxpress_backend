package com.autoxpress;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.entity.ProductEntity;
import com.autoxpress.entity.StockBatchEntity;
import com.autoxpress.entity.SupplierEntity;
import com.autoxpress.repository.ProductRepository;
import com.autoxpress.repository.StockBatchRepository;
import com.autoxpress.repository.SupplierRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/** Stock batches screen: record each imported delivery (replaces the "4quire" book). */
@RestController
@RequestMapping("/api/batches")
public class Batch {

    private final StockBatchRepository batches;
    private final ProductRepository products;
    private final SupplierRepository suppliers;

    public Batch(StockBatchRepository batches, ProductRepository products, SupplierRepository suppliers) {
        this.batches = batches;
        this.products = products;
        this.suppliers = suppliers;
    }

    public record BatchRequest(
            @NotNull(message = "Product is required") Integer productId,
            @NotNull(message = "Supplier is required") Integer supplierId,
            @NotNull(message = "Date received is required") LocalDate dateReceived,
            @NotNull(message = "Quantity is required") @Positive(message = "Quantity must be at least 1") Integer qtyReceived,
            @NotNull(message = "Unit cost is required") @PositiveOrZero(message = "Unit cost cannot be negative") BigDecimal unitCost,
            @NotNull(message = "Resale price is required") @PositiveOrZero(message = "Resale price cannot be negative") BigDecimal resalePrice) {
    }

    // Stock Batches table
    public record BatchResponse(Integer batchId, String product, String supplier, String dateReceived,
                                Integer qtyReceived, Integer qtyRemaining, BigDecimal unitCost, BigDecimal resalePrice) {
    }

    // New Sale dropdown
    public record AvailableBatchResponse(Integer batchId, String product, BigDecimal resalePrice, Integer qtyRemaining) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<BatchResponse> list() {
        return batches.findAllWithDetails().stream()
                .map(b -> new BatchResponse(b.getBatchId(), b.getProduct().getName(), b.getSupplier().getName(),
                        b.getDateReceived().toString(), b.getQtyReceived(), b.getQtyRemaining(),
                        b.getUnitCost(), b.getResalePrice()))
                .toList();
    }

    // Batches that still have stock: these fill the dropdown on the New Sale screen
    @GetMapping("/available")
    @Transactional(readOnly = true)
    public List<AvailableBatchResponse> available() {
        return batches.findAvailable().stream()
                .map(b -> new AvailableBatchResponse(b.getBatchId(), b.getProduct().getName(),
                        b.getResalePrice(), b.getQtyRemaining()))
                .toList();
    }

    @PostMapping
    @Transactional
    public Map<String, String> create(@Valid @RequestBody BatchRequest body) {
        ProductEntity product = products.findById(body.productId())
                .orElseThrow(() -> new ApiException(400, "Product not found."));
        SupplierEntity supplier = suppliers.findById(body.supplierId())
                .orElseThrow(() -> new ApiException(400, "Supplier not found."));
        // The constructor sets qty_remaining = qty_received for a new batch
        batches.saveAndFlush(new StockBatchEntity(product, supplier, body.dateReceived(),
                body.qtyReceived(), body.unitCost(), body.resalePrice()));
        return Map.of("message", "Stock batch saved.");
    }
}
