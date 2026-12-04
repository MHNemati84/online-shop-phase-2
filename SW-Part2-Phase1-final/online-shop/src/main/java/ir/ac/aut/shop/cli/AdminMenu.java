package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.Category;
import ir.ac.aut.shop.model.CategoryId;
import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.Order;
import ir.ac.aut.shop.model.OrderStatus;
import ir.ac.aut.shop.model.Product;
import ir.ac.aut.shop.model.ProductDetails;
import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.StockChange;
import ir.ac.aut.shop.model.UserRole;
import ir.ac.aut.shop.service.AuthService;
import ir.ac.aut.shop.service.CategoryService;
import ir.ac.aut.shop.service.InventoryService;
import ir.ac.aut.shop.service.OrderService;
import ir.ac.aut.shop.service.ProductService;
import ir.ac.aut.shop.service.exception.ShopException;

import java.util.List;

/**
 * منوی پنل مدیریت؛ ایجاد و ویرایش محصول، مدیریت موجودی و سفارش‌ها.
 * ورود به این منو تنها برای نقش مدیر مجاز است.
 */
public class AdminMenu {

    private final ConsoleIo io;
    private final AuthService authService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final OrderService orderService;
    private final InventoryService inventoryService;

    public AdminMenu(ConsoleIo io, AuthService authService, CategoryService categoryService,
                     ProductService productService, OrderService orderService,
                     InventoryService inventoryService) {
        this.io = io;
        this.authService = authService;
        this.categoryService = categoryService;
        this.productService = productService;
        this.orderService = orderService;
        this.inventoryService = inventoryService;
    }

    public void show() {
        if (authService.currentUser().filter(user -> user.role() == UserRole.ADMIN).isEmpty()) {
            throw new SecurityException("دسترسی به پنل مدیریت فقط برای مدیر مجاز است");
        }
        while (true) {
            io.printSeparator();
            io.printLine("=== پنل مدیریت ===");
            io.printLine("1. ایجاد دسته‌بندی");
            io.printLine("2. ایجاد محصول");
            io.printLine("3. ویرایش محصول");
            io.printLine("4. غیرفعال کردن محصول");
            io.printLine("5. مشاهده موجودی محصولات");
            io.printLine("6. تغییر موجودی محصول");
            io.printLine("7. مشاهده همه سفارش‌ها");
            io.printLine("0. بازگشت");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> createCategory();
                case 2 -> createProduct();
                case 3 -> updateProduct();
                case 4 -> deactivateProduct();
                case 5 -> viewStock();
                case 6 -> changeStock();
                case 7 -> listAllOrders();
                case 0 -> {
                    return;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void createCategory() {
        try {
            String name = io.readNonEmptyLine("نام دسته‌بندی:");
            Category category = categoryService.createCategory(name);
            io.printLine("دسته‌بندی «" + category.name() + "» با شناسه "
                    + category.id().value() + " ایجاد شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void createProduct() {
        try {
            ProductDetails details = readProductDetails(null);
            int initialStock = io.readInt("موجودی اولیه:");
            Product product = productService.createProduct(details, initialStock);
            io.printLine("محصول «" + product.name() + "» با شناسه "
                    + product.id().value() + " ایجاد شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void updateProduct() {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            Product currentProduct = productService.findProduct(productId);
            ProductDetails details = readProductDetails(currentProduct.details());
            productService.updateProduct(productId, details);
            io.printLine("اطلاعات محصول با موفقیت به‌روزرسانی شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void deactivateProduct() {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            productService.deactivateProduct(productId);
            io.printLine("محصول غیرفعال شد؛ سفارش‌های پیشین دست‌نخورده باقی می‌مانند.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void viewStock() {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            int stock = inventoryService.viewStock(productId);
            List<StockChange> history = inventoryService.stockChangesOf(productId);
            io.printLine("موجودی فعلی: " + stock);
            if (history.isEmpty()) {
                io.printLine("تغییر دستی موجودی برای این محصول ثبت نشده است.");
                return;
            }
            io.printLine("سابقه تغییرات موجودی:");
            for (StockChange change : history) {
                io.printLine("- " + change.createdAt() + ": "
                        + (change.quantityChange() > 0 ? "افزایش" : "کاهش")
                        + " " + Math.abs(change.quantityChange()));
            }
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void changeStock() {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            int quantityChange = io.readInt("مقدار تغییر (مثبت برای افزایش، منفی برای کاهش):");
            StockChange change = inventoryService.changeStock(productId, quantityChange);
            io.printLine("موجودی جدید: " + inventoryService.viewStock(productId)
                    + " | ثبت سابقه: " + change.id().value());
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void listAllOrders() {
        List<Order> orders = selectOrdersByStatus();
        if (orders.isEmpty()) {
            io.printLine("سفارشی با این وضعیت یافت نشد.");
            return;
        }
        for (Order order : orders) {
            io.printLine("[" + order.id().value() + "] مشتری: " + order.customerId().value()
                    + " | مبلغ: " + order.totalAmount().amount()
                    + " | وضعیت: " + order.status().displayName()
                    + " | تاریخ ثبت: " + order.createdAt().toLocalDate());
        }
    }

    private List<Order> selectOrdersByStatus() {
        OrderStatus[] statuses = OrderStatus.values();
        io.printLine("0. همه وضعیت‌ها");
        for (int index = 0; index < statuses.length; index++) {
            io.printLine((index + 1) + ". " + statuses[index].displayName());
        }
        int choice = io.readInt("وضعیت موردنظر را انتخاب کنید:");
        if (choice == 0) {
            return orderService.listAllOrders();
        }
        if (choice < 1 || choice > statuses.length) {
            io.printError("گزینه انتخابی معتبر نیست؛ همه سفارش‌ها نمایش داده می‌شود.");
            return orderService.listAllOrders();
        }
        return orderService.listOrdersByStatus(statuses[choice - 1]);
    }

    private ProductDetails readProductDetails(ProductDetails currentDetails) {
        String name = io.readNonEmptyLine("نام محصول:");
        String description = io.readLine("توضیحات:");
        Money price = Money.of(io.readNonEmptyLine("قیمت:"));
        io.printLine("دسته‌بندی‌های موجود:");
        for (Category category : categoryService.listActiveCategories()) {
            io.printLine("[" + category.id().value() + "] " + category.name());
        }
        String categoryId = io.readNonEmptyLine("شناسه دسته‌بندی:");
        String brand = io.readNonEmptyLine("برند:");
        String imagesText = io.readLine(
                "مسیر تصاویر با جداکننده | (خالی: حفظ تصاویر قبلی؛ -: حذف همه):");
        List<String> imageUrls = currentDetails == null ? List.of() : currentDetails.imageUrls();
        if (imagesText.equals("-")) {
            imageUrls = List.of();
        } else if (!imagesText.isBlank()) {
            imageUrls = List.of(imagesText.split("\\s*\\|\\s*", -1));
            if (imageUrls.stream().anyMatch(String::isBlank)) {
                throw new IllegalArgumentException("مسیر تصویر نمی‌تواند خالی باشد");
            }
        }
        return new ProductDetails(
                name,
                description,
                price,
                new CategoryId(categoryId),
                brand,
                imageUrls);
    }
}
