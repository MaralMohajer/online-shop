package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.example.model.Product;
import org.example.model.StockChange;
import org.example.model.User;

/** Changes stock and keeps its audit history. */
public class InventoryService {

    private final ProductService productService;
    private final List<StockChange> stockHistory = new ArrayList<>();

    public InventoryService(ProductService productService) {
        this.productService = productService;
    }

    public StockChange changeStock(User admin, String productId, int delta) {
        requireAdmin(admin);
        Product product = productService.getProduct(productId);
        product.changeStock(delta);
        StockChange change = new StockChange(productId, delta, product.getStock(),
                admin.getId(), LocalDateTime.now());
        stockHistory.add(change);
        return change;
    }

    public List<StockChange> getStockHistory(User admin) {
        requireAdmin(admin);
        return List.copyOf(stockHistory);
    }

    private static void requireAdmin(User admin) {
        if (admin == null || !admin.isAdmin()) {
            throw new IllegalStateException("Only admins can manage stock.");
        }
    }
}
