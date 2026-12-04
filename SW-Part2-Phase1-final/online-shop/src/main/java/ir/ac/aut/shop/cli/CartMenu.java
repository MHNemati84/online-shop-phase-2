package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.Cart;
import ir.ac.aut.shop.model.CartLine;
import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.Quantity;
import ir.ac.aut.shop.model.UserId;
import ir.ac.aut.shop.service.CartService;
import ir.ac.aut.shop.service.exception.ShopException;

/**
 * منوی مشاهده و مدیریت سبد خرید.
 */
public class CartMenu {

    private final ConsoleIo io;
    private final CartService cartService;

    public CartMenu(ConsoleIo io, CartService cartService) {
        this.io = io;
        this.cartService = cartService;
    }

    public void show(UserId customerId) {
        while (true) {
            io.printSeparator();
            io.printLine("=== سبد خرید ===");
            io.printLine("1. مشاهده سبد خرید");
            io.printLine("2. افزودن محصول به سبد");
            io.printLine("3. تغییر تعداد محصول");
            io.printLine("4. حذف محصول از سبد");
            io.printLine("5. خالی کردن سبد خرید");
            io.printLine("0. بازگشت");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> viewCart(customerId);
                case 2 -> addToCart(customerId);
                case 3 -> changeQuantity(customerId);
                case 4 -> removeProduct(customerId);
                case 5 -> clearCart(customerId);
                case 0 -> {
                    return;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void viewCart(UserId customerId) {
        try {
            Cart cart = cartService.viewCart(customerId);
            if (cart.isEmpty()) {
                io.printLine("سبد خرید شما خالی است.");
                return;
            }
            io.printLine("اقلام سبد خرید:");
            for (CartLine line : cart.lines()) {
                io.printLine("- [" + line.product().id().value() + "] "
                        + line.product().name()
                        + " | تعداد: " + line.quantity().value()
                        + " | قیمت واحد: " + line.product().price().amount()
                        + " | مبلغ قلم: " + line.lineTotal().amount());
            }
            io.printLine("مبلغ کل (محاسبه‌شده توسط سیستم): " + cart.totalAmount().amount());
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void addToCart(UserId customerId) {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            int quantityValue = io.readPositiveInt("تعداد:");
            cartService.addToCart(customerId, productId, new Quantity(quantityValue));
            io.printLine("محصول به سبد خرید افزوده شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void changeQuantity(UserId customerId) {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            int quantityValue = io.readPositiveInt("تعداد جدید:");
            cartService.changeQuantity(customerId, productId, new Quantity(quantityValue));
            io.printLine("تعداد محصول تغییر کرد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void removeProduct(UserId customerId) {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            cartService.removeProduct(customerId, productId);
            io.printLine("محصول از سبد خرید حذف شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void clearCart(UserId customerId) {
        try {
            cartService.clearCart(customerId);
            io.printLine("سبد خرید کاملاً خالی شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }
}
