package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.StockChange;
import ir.ac.aut.shop.model.StockChangeId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * سرویس موجودی کالا؛ تغییرات موجودی را ثبت و سابقه حسابرسی انبار را نگه می‌دارد.
 */
public class InventoryService {

    private final ProductService productService;
    private final AuthService authService;
    private final List<StockChange> stockChanges = new ArrayList<>();
    private long nextStockChangeIdValue = 1;

    public InventoryService(ProductService productService, AuthService authService) {
        this.productService = productService;
        this.authService = authService;
    }

    /**
     * REQUIRES: محصول موجود باشد.
     * EFFECTS: موجودی به‌روز محصول را برمی‌گرداند.
     */
    public int viewStock(ProductId productId) {
        authService.requireAdmin();
        return productService.findStoredProduct(productId).stock();
    }

    /**
     * REQUIRES: محصول موجود باشد و نتیجه تغییر، موجودی منفی نباشد.
     * MODIFIES: موجودی محصول و سابقه انبار.
     * EFFECTS: موجودی محصول به اندازه quantityChange (مثبت یا منفی) تغییر می‌کند
     * و این تغییر در سابقه حسابرسی ثبت می‌شود.
     */
    public StockChange changeStock(ProductId productId, int quantityChange) {
        authService.requireAdmin();
        if (quantityChange == 0) {
            throw new IllegalArgumentException("مقدار تغییر موجودی نمی‌تواند صفر باشد");
        }
        productService.findStoredProduct(productId).changeStock(quantityChange);
        StockChange stockChange = new StockChange(
                new StockChangeId("SC-" + nextStockChangeIdValue++),
                productId,
                quantityChange,
                LocalDateTime.now());
        stockChanges.add(stockChange);
        return stockChange;
    }

    /**
     * EFFECTS: سابقه تغییرات موجودی محصول را از قدیمی‌ترین به جدیدترین برمی‌گرداند.
     */
    public List<StockChange> stockChangesOf(ProductId productId) {
        authService.requireAdmin();
        return stockChanges.stream()
                .filter(change -> change.productId().equals(productId))
                .toList();
    }
}
