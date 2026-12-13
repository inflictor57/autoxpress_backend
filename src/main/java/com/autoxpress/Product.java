package com.autoxpress;

import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autoxpress.entity.CategoryEntity;
import com.autoxpress.entity.ProductEntity;
import com.autoxpress.repository.CategoryRepository;
import com.autoxpress.repository.ProductRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Products screen: list/search, add, edit, delete. */
@RestController
@RequestMapping("/api/products")
public class Product {

    private final ProductRepository products;
    private final CategoryRepository categories;

    public Product(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    // The data the browser must send when saving a product
    public record ProductRequest(
            @NotNull(message = "Category is required") Integer categoryId,
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Brand is required") String brand,
            @NotBlank(message = "Condition is required")
            @Pattern(regexp = "New|Used", message = "Condition must be New or Used") String itemCondition) {
    }

    // The data we send back for each product (Jackson turns itemCondition into "item_condition", and so on)
    public record ProductResponse(Integer productId, String name, String brand, String itemCondition,
                                  Integer categoryId, String category) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ProductResponse> list(@RequestParam(name = "search", required = false) String search) {
        String like = "%" + (search == null ? "" : search.trim()) + "%";
        return products.search(like).stream()
                .map(p -> new ProductResponse(p.getProductId(), p.getName(), p.getBrand(), p.getItemCondition(),
                        p.getCategory().getCategoryId(), p.getCategory().getName()))
                .toList();
    }

    @PostMapping
    @Transactional
    public Map<String, String> create(@Valid @RequestBody ProductRequest body) {
        CategoryEntity category = findCategory(body.categoryId());
        products.saveAndFlush(new ProductEntity(category, body.name().trim(), body.brand().trim(), body.itemCondition()));
        return Map.of("message", "Product saved.");
    }

    @PutMapping("/{id}")
    @Transactional
    public Map<String, String> update(@PathVariable("id") int id, @Valid @RequestBody ProductRequest body) {
        ProductEntity product = products.findById(id)
                .orElseThrow(() -> new ApiException(404, "Product not found."));
        product.setCategory(findCategory(body.categoryId()));
        product.setName(body.name().trim());
        product.setBrand(body.brand().trim());
        product.setItemCondition(body.itemCondition());
        products.saveAndFlush(product);
        return Map.of("message", "Product updated.");
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Map<String, String> delete(@PathVariable("id") int id) {
        if (!products.existsById(id)) {
            throw new ApiException(404, "Product not found.");
        }
        products.deleteById(id);
        products.flush(); // run the DELETE now, so "still in use" errors are reported to the browser
        return Map.of("message", "Product deleted.");
    }

    private CategoryEntity findCategory(Integer categoryId) {
        return categories.findById(categoryId)
                .orElseThrow(() -> new ApiException(400, "Category not found."));
    }
}
