package ir.ac.aut.shop;

import ir.ac.aut.shop.model.Address;
import ir.ac.aut.shop.model.AddressDetails;
import ir.ac.aut.shop.model.Cart;
import ir.ac.aut.shop.model.CartLine;
import ir.ac.aut.shop.model.Category;
import ir.ac.aut.shop.model.CategoryId;
import ir.ac.aut.shop.model.EmailAddress;
import ir.ac.aut.shop.model.MobileNumber;
import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.Order;
import ir.ac.aut.shop.model.OrderId;
import ir.ac.aut.shop.model.OrderLine;
import ir.ac.aut.shop.model.OrderStatus;
import ir.ac.aut.shop.model.Password;
import ir.ac.aut.shop.model.Payment;
import ir.ac.aut.shop.model.PaymentId;
import ir.ac.aut.shop.model.PaymentStatus;
import ir.ac.aut.shop.model.Product;
import ir.ac.aut.shop.model.ProductDetails;
import ir.ac.aut.shop.model.ProductFilter;
import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.Quantity;
import ir.ac.aut.shop.model.Rating;
import ir.ac.aut.shop.model.Review;
import ir.ac.aut.shop.model.ReviewId;
import ir.ac.aut.shop.model.ShippingAddress;
import ir.ac.aut.shop.model.SortOption;
import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.model.UserRole;
import ir.ac.aut.shop.service.AuthService;
import ir.ac.aut.shop.service.CartService;
import ir.ac.aut.shop.service.CategoryService;
import ir.ac.aut.shop.service.InventoryService;
import ir.ac.aut.shop.service.OrderService;
import ir.ac.aut.shop.service.PaymentGateway;
import ir.ac.aut.shop.service.PaymentOutcome;
import ir.ac.aut.shop.service.PaymentService;
import ir.ac.aut.shop.service.ProductService;
import ir.ac.aut.shop.service.ReviewService;
import ir.ac.aut.shop.service.SimulatedPaymentGateway;
import ir.ac.aut.shop.service.UserService;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Standalone, dependency-free acceptance/regression test runner for the 36 user stories. Run with
 * scripts/run-tests.sh or compile all sources and run this class.
 */
public final class ShopAcceptanceTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        run("US-01", ShopAcceptanceTests::registration);
        run("US-02", ShopAcceptanceTests::login);
        run("US-03", ShopAcceptanceTests::logout);
        run("US-04", ShopAcceptanceTests::passwordReset);
        run("US-05", ShopAcceptanceTests::profileView);
        run("US-06", ShopAcceptanceTests::profileUpdate);
        run("US-07", ShopAcceptanceTests::addresses);
        run("US-08", ShopAcceptanceTests::activeProducts);
        run("US-09", ShopAcceptanceTests::productDetails);
        run("US-10", ShopAcceptanceTests::productSearch);
        run("US-11", ShopAcceptanceTests::productFilter);
        run("US-12", ShopAcceptanceTests::productSort);
        run("US-13", ShopAcceptanceTests::categories);
        run("US-14", ShopAcceptanceTests::categoryProducts);
        run("US-15", ShopAcceptanceTests::addToCart);
        run("US-16", ShopAcceptanceTests::viewCart);
        run("US-17", ShopAcceptanceTests::changeCartQuantity);
        run("US-18", ShopAcceptanceTests::removeFromCart);
        run("US-19", ShopAcceptanceTests::clearCart);
        run("US-20", ShopAcceptanceTests::checkout);
        run("US-21", ShopAcceptanceTests::shippingAddress);
        run("US-22", ShopAcceptanceTests::finalAmount);
        run("US-23", ShopAcceptanceTests::paymentSuccessful);
        run("US-24", ShopAcceptanceTests::paymentFailedRetry);
        run("US-25", ShopAcceptanceTests::paymentConfirmation);
        run("US-26", ShopAcceptanceTests::ordersOfUser);
        run("US-27", ShopAcceptanceTests::orderOwnership);
        run("US-28", ShopAcceptanceTests::stockView);
        run("US-29", ShopAcceptanceTests::stockChange);
        run("US-30", ShopAcceptanceTests::addReview);
        run("US-31", ShopAcceptanceTests::addRating);
        run("US-32", ShopAcceptanceTests::reviewView);
        run("US-33", ShopAcceptanceTests::createProduct);
        run("US-34", ShopAcceptanceTests::editProduct);
        run("US-35", ShopAcceptanceTests::deactivateProduct);
        run("US-36", ShopAcceptanceTests::manageOrders);
        run("REG-stock-atomicity", ShopAcceptanceTests::stockAtomicity);
        run("REG-cart-snapshot", ShopAcceptanceTests::cartSnapshot);
        run("REG-unique-address-ids", ShopAcceptanceTests::addressIdsAfterDeletion);
        run("REG-password-storage", ShopAcceptanceTests::securePasswordHash);
        run("REG-order-amount-invariant", ShopAcceptanceTests::orderAmountInvariant);
        run("REG-line-value-invariants", ShopAcceptanceTests::lineValueInvariants);
        run("REG-product-created-at", ShopAcceptanceTests::productCreatedAtInvariant);
        run("REG-review-created-at", ShopAcceptanceTests::reviewCreatedAtInvariant);
        run("REG-filter-value-equality", ShopAcceptanceTests::filterValueEquality);
        run("REG-address-default", ShopAcceptanceTests::defaultAddressInvariant);
        run("REG-rejected-login-session", ShopAcceptanceTests::rejectedLoginClearsSession);
        run("REG-successful-payment-terminal", ShopAcceptanceTests::successfulPaymentCannotFail);
        run("REG-quantity-null-guards", ShopAcceptanceTests::quantityNullGuards);
        run("REG-duplicate-payment-reference", ShopAcceptanceTests::duplicatePaymentReference);
        run("REG-comment-without-rating", ShopAcceptanceTests::commentWithoutRating);
        run(
                "REG-locale-independent-identifiers",
                ShopAcceptanceTests::localeIndependentIdentifiers);
        run("REG-password-recovery-proof", ShopAcceptanceTests::passwordRecoveryProof);
        run("REG-default-address-demotion", ShopAcceptanceTests::defaultAddressDemotion);
        run("REG-cli-details-images", ShopAcceptanceTests::cliDetailsAndImages);
        run("REG-cli-comment-only", ShopAcceptanceTests::cliCommentOnly);
        run("REG-cli-eof", ShopAcceptanceTests::cliEof);
        run("REG-cli-authorization", ShopAcceptanceTests::cliAuthorization);
        run("REG-service-authorization", ShopAcceptanceTests::serviceAuthorization);
        run("REG-payment-transition", ShopAcceptanceTests::paymentTransition);
        run("REG-detached-state", ShopAcceptanceTests::detachedState);
        System.out.println("RESULT: " + passed + " PASS, " + failed + " FAIL");
        if (failed > 0) System.exit(1);
    }

    private static void run(String id, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS " + id);
        } catch (Throwable problem) {
            failed++;
            System.out.println("FAIL " + id + ": " + problem);
            problem.printStackTrace(System.out);
        }
    }

    private static void ok(boolean condition, String why) {
        if (!condition) throw new AssertionError(why);
    }

    private static void eq(Object actual, Object expected) {
        ok(expected.equals(actual), "Expected " + expected + " but was " + actual);
    }

    private static void invalid(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException
                | IllegalStateException
                | ir.ac.aut.shop.service.exception.ShopException expected) {
            return;
        }
        throw new AssertionError("Expected a controlled validation failure");
    }

    private static final class F {
        final UserService users =
                new UserService(
                        new EmailAddress("admin@example.com"),
                        null,
                        Password.fromPlainText("adminpass"),
                        "Admin");
        final AuthService auth = new AuthService(users);
        final CategoryService categories = new CategoryService(auth);
        final ProductService products = new ProductService(categories, auth);
        final CartService carts = new CartService(products, auth);
        final OrderService orders;
        final AtomicBoolean approve = new AtomicBoolean(true);
        final PaymentService payments;
        final ReviewService reviews;
        final InventoryService inventory = new InventoryService(products, auth);
        final User customer =
                users.register(
                        new EmailAddress("client@example.com"),
                        null,
                        Password.fromPlainText("clientpass"),
                        "Customer",
                        UserRole.CUSTOMER);
        final User stranger =
                users.register(
                        null,
                        new MobileNumber("09129990001"),
                        Password.fromPlainText("pass12345"),
                        "Other",
                        UserRole.CUSTOMER);
        final Category category;
        final Product p;
        final Product p2;
        final Address address;

        F() {
            this(null);
        }

        F(PaymentGateway gateway) {
            PaymentGateway configuredGateway =
                    gateway == null ? new SimulatedPaymentGateway(approve::get) : gateway;
            orders = new OrderService(users, carts, products, auth);
            payments = new PaymentService(orders, configuredGateway);
            reviews = new ReviewService(users, products, orders);
            loginAdmin();
            category = categories.createCategory("Gadgets");
            p =
                    products.createProduct(
                            new ProductDetails(
                                    "Laptop",
                                    "fast laptop",
                                    Money.of("100"),
                                    category.id(),
                                    "ACME",
                                    List.of("x.png")),
                            10);
            p2 =
                    products.createProduct(
                            new ProductDetails(
                                    "Mouse",
                                    "optical",
                                    Money.of("20"),
                                    category.id(),
                                    "ACME",
                                    List.of()),
                            10);
            loginCustomer();
            address = users.addAddress(customer.id(), addressDetails("Home"));
        }

        void loginAdmin() {
            auth.login("admin@example.com", "adminpass");
        }

        void loginCustomer() {
            auth.login("client@example.com", "clientpass");
        }

        void loginStranger() {
            auth.login("09129990001", "pass12345");
        }

        Order current(Order order) {
            return orders.viewOrderDetails(customer.id(), order.id());
        }

        Order pending() {
            carts.addToCart(customer.id(), p.id(), new Quantity(2));
            return orders.placeOrder(customer.id(), address.id());
        }

        Order paid() {
            Order order = pending();
            payments.payOrder(order.id());
            return current(order);
        }
    }

    private static AddressDetails addressDetails(String title) {
        return new AddressDetails(
                "Recipient",
                new MobileNumber("09123456789"),
                "IR",
                "Tehran",
                "Main Street 12",
                "1234567890",
                title,
                true);
    }

    private static void registration() {
        F f = new F();
        eq(f.customer.email().value(), "client@example.com");
        ok(f.customer.mobile() == null, "email alone must suffice");
        eq(f.stranger.mobile().value(), "09129990001");
        invalid(
                () ->
                        f.users.register(
                                null, null, Password.fromPlainText("x"), "X", UserRole.CUSTOMER));
        invalid(
                () ->
                        f.users.register(
                                new EmailAddress("client@example.com"),
                                null,
                                Password.fromPlainText("x"),
                                "X",
                                UserRole.CUSTOMER));
        invalid(() -> new EmailAddress("not-an-email"));
    }

    private static void login() {
        F f = new F();
        eq(f.auth.login("CLIENT@EXAMPLE.COM", "clientpass").id(), f.customer.id());
        invalid(() -> f.auth.login("client@example.com", "bad"));
    }

    private static void logout() {
        F f = new F();
        f.auth.login("client@example.com", "clientpass");
        f.auth.logout();
        ok(f.auth.currentUser().isEmpty(), "logout failed");
    }

    private static void passwordReset() {
        F f = new F();
        f.auth.resetPassword(
                "client@example.com",
                f.auth.createRecoveryCode(f.customer.id(), "clientpass"),
                "newpass");
        eq(f.auth.login("client@example.com", "newpass").id(), f.customer.id());
    }

    private static void profileView() {
        F f = new F();
        eq(f.users.viewProfile(f.customer.id()).fullName(), "Customer");
        ok(!f.customer.toString().contains("clientpass"), "password leaked");
    }

    private static void profileUpdate() {
        F f = new F();
        f.users.updateProfile(f.customer.id(), null, new MobileNumber("09120000222"), "Renamed");
        eq(f.auth.login("09120000222", "clientpass").fullName(), "Renamed");
        invalid(() -> f.auth.login("client@example.com", "clientpass"));
        f.auth.login("09120000222", "clientpass");
        invalid(() -> f.users.updateProfile(f.customer.id(), null, f.stranger.mobile(), "Nope"));
        eq(f.users.viewProfile(f.customer.id()).fullName(), "Renamed");
        invalid(() -> f.users.updateProfile(f.customer.id(), null, null, "Invalid"));
    }

    private static void addresses() {
        F f = new F();
        Address next = f.users.addAddress(f.customer.id(), addressDetails("Work"));
        ok(
                !f.users.addressOf(f.customer.id(), f.address.id()).isDefaultAddress()
                        && next.isDefaultAddress(),
                "default flags");
        f.users.updateAddress(f.customer.id(), f.address.id(), addressDetails("Changed"));
        eq(f.users.addressOf(f.customer.id(), f.address.id()).title(), "Changed");
        f.users.removeAddress(f.customer.id(), next.id());
        eq(f.users.viewProfile(f.customer.id()).addresses().size(), 1);
        ok(
                f.users.viewProfile(f.customer.id()).addresses().get(0).isDefaultAddress(),
                "remaining should be default");
        invalid(() -> f.users.addressOf(f.stranger.id(), f.address.id()));
    }

    private static void activeProducts() {
        F f = new F();
        f.loginAdmin();
        f.products.deactivateProduct(f.p.id());
        ok(
                f.products.listActiveProducts().stream()
                        .noneMatch(product -> product.id().equals(f.p.id())),
                "inactive product listed");
    }

    private static void productDetails() {
        F f = new F();
        eq(f.products.findProduct(f.p.id()).imageUrls().get(0), "x.png");
        f.loginAdmin();
        f.products.deactivateProduct(f.p.id());
        f.loginCustomer();
        invalid(() -> f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(1)));
    }

    private static void productSearch() {
        F f = new F();
        eq(f.products.searchProducts("laptop").size(), 1);
        f.loginAdmin();
        f.products.deactivateProduct(f.p.id());
        eq(f.products.searchProducts("laptop").size(), 0);
        invalid(() -> f.products.searchProducts("x".repeat(101)));
    }

    private static void productFilter() {
        F f = new F();
        eq(
                f.products
                        .filterProducts(
                                ProductFilter.unfiltered()
                                        .withPriceRange(Money.of("50"), Money.of("150")))
                        .size(),
                1);
        invalid(() -> ProductFilter.unfiltered().withPriceRange(Money.of("200"), Money.of("50")));
        invalid(
                () ->
                        f.products.filterProducts(
                                ProductFilter.unfiltered().withCategory(new CategoryId("none"))));
    }

    private static void productSort() {
        F f = new F();
        eq(
                f.products
                        .sortProducts(f.products.listActiveProducts(), SortOption.CHEAPEST)
                        .get(0)
                        .id(),
                f.p2.id());
    }

    private static void categories() {
        F f = new F();
        f.loginAdmin();
        ok(
                f.categories.listActiveCategories().stream()
                        .anyMatch(category -> category.id().equals(f.category.id())),
                "active categories");
        invalid(() -> f.categories.createCategory(""));
    }

    private static void categoryProducts() {
        F f = new F();
        eq(f.products.listActiveProductsByCategory(f.category.id()).size(), 2);
    }

    private static void addToCart() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(2));
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(3));
        eq(f.carts.viewCart(f.customer.id()).quantityOf(f.p.id()), 5);
        invalid(() -> f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(6)));
    }

    private static void viewCart() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(2));
        eq(f.carts.viewCart(f.customer.id()).totalAmount(), Money.of("200"));
        f.loginStranger();
        eq(f.carts.viewCart(f.stranger.id()).lines().size(), 0);
    }

    private static void changeCartQuantity() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(1));
        f.carts.changeQuantity(f.customer.id(), f.p.id(), new Quantity(3));
        eq(f.carts.viewCart(f.customer.id()).quantityOf(f.p.id()), 3);
        invalid(() -> new Quantity(0));
        invalid(() -> f.carts.changeQuantity(f.customer.id(), f.p.id(), new Quantity(11)));
    }

    private static void removeFromCart() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(1));
        f.carts.removeProduct(f.customer.id(), f.p.id());
        eq(f.carts.viewCart(f.customer.id()).quantityOf(f.p.id()), 0);
        invalid(() -> f.carts.removeProduct(f.customer.id(), f.p.id()));
    }

    private static void clearCart() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(2));
        f.carts.clearCart(f.customer.id());
        ok(f.carts.viewCart(f.customer.id()).isEmpty(), "cart not empty");
        eq(f.carts.viewCart(f.customer.id()).totalAmount(), Money.zero());
    }

    private static void checkout() {
        F f = new F();
        invalid(() -> f.orders.placeOrder(f.customer.id(), f.address.id()));
        Order o = f.pending();
        eq(o.status(), OrderStatus.AWAITING_PAYMENT);
    }

    private static void shippingAddress() {
        F f = new F();
        f.loginStranger();
        f.carts.addToCart(f.stranger.id(), f.p.id(), new Quantity(1));
        invalid(() -> f.orders.placeOrder(f.stranger.id(), f.address.id()));
    }

    private static void finalAmount() {
        F f = new F();
        Order o = f.pending();
        eq(f.orders.finalAmountOf(o.id()), Money.of("200"));
        f.loginAdmin();
        f.products.updateProduct(
                f.p.id(),
                new ProductDetails(
                        "Changed", "x", Money.of("999"), f.category.id(), "ACME", List.of()));
        f.loginCustomer();
        eq(f.orders.finalAmountOf(o.id()), Money.of("200"));
    }

    private static void paymentSuccessful() {
        F f = new F();
        Order order = f.paid();
        eq(order.status(), OrderStatus.PAID);
        f.loginAdmin();
        eq(f.inventory.viewStock(f.p.id()), 8);
    }

    private static void paymentFailedRetry() {
        F f = new F();
        Order o = f.pending();
        f.approve.set(false);
        eq(f.payments.payOrder(o.id()).status(), PaymentStatus.FAILED);
        eq(f.payments.payOrder(o.id()).status(), PaymentStatus.FAILED);
        eq(f.current(o).status(), OrderStatus.PAYMENT_FAILED);
        f.approve.set(true);
        eq(f.payments.payOrder(o.id()).status(), PaymentStatus.SUCCESSFUL);
    }

    private static void paymentConfirmation() {
        AtomicBoolean validAmount = new AtomicBoolean(false);
        F f =
                new F(
                        (id, amount) ->
                                validAmount.get()
                                        ? new PaymentOutcome(true, amount, "RIGHT")
                                        : new PaymentOutcome(
                                                true, amount.add(Money.of("1")), "WRONG"));
        Order order = f.pending();
        eq(f.payments.payOrder(order.id()).status(), PaymentStatus.FAILED);
        eq(f.current(order).status(), OrderStatus.PAYMENT_FAILED);
        validAmount.set(true);
        f.payments.payOrder(order.id());
        invalid(() -> f.payments.payOrder(order.id()));
    }

    private static void ordersOfUser() {
        F f = new F();
        f.pending();
        eq(f.orders.ordersOf(f.customer.id()).size(), 1);
        f.loginStranger();
        eq(f.orders.ordersOf(f.stranger.id()).size(), 0);
    }

    private static void orderOwnership() {
        F f = new F();
        Order o = f.pending();
        invalid(() -> f.orders.viewOrderDetails(f.stranger.id(), o.id()));
        eq(f.orders.viewOrderDetails(f.customer.id(), o.id()).id(), o.id());
    }

    private static void stockView() {
        F f = new F();
        f.loginAdmin();
        eq(f.inventory.viewStock(f.p.id()), 10);
    }

    private static void stockChange() {
        F f = new F();
        f.loginAdmin();
        f.inventory.changeStock(f.p.id(), -3);
        eq(f.inventory.viewStock(f.p.id()), 7);
        eq(f.inventory.stockChangesOf(f.p.id()).size(), 1);
        invalid(() -> f.inventory.changeStock(f.p.id(), -8));
        eq(f.inventory.stockChangesOf(f.p.id()).size(), 1);
    }

    private static void addReview() {
        F f = new F();
        invalid(() -> f.reviews.addReview(f.customer.id(), f.p.id(), new Rating(4), "Nice"));
        f.paid();
        eq(
                f.reviews.addReview(f.customer.id(), f.p.id(), new Rating(5), "Nice").commentText(),
                "Nice");
        invalid(() -> f.reviews.addReview(f.customer.id(), f.p.id(), new Rating(5), " "));
        invalid(
                () ->
                        f.reviews.addReview(
                                f.customer.id(), f.p.id(), new Rating(5), "a".repeat(501)));
    }

    private static void addRating() {
        F f = new F();
        f.paid();
        f.reviews.addRating(f.customer.id(), f.p.id(), new Rating(4));
        eq(f.products.findProduct(f.p.id()).averageRating(), 4.0);
        invalid(() -> new Rating(0));
        invalid(() -> new Rating(6));
    }

    private static void reviewView() {
        F f = new F();
        f.paid();
        f.reviews.addReview(f.customer.id(), f.p.id(), new Rating(3), "works");
        eq(f.reviews.reviewsOf(f.p.id()).size(), 1);
        ok(
                !f.reviews.maskedDisplayName(f.customer.id()).contains("Customer"),
                "personal name exposed");
    }

    private static void createProduct() {
        F f = new F();
        f.loginAdmin();
        invalid(
                () ->
                        f.products.createProduct(
                                new ProductDetails(
                                        "", "", Money.of("0"), f.category.id(), "ACME", List.of()),
                                0));
        invalid(
                () ->
                        f.products.createProduct(
                                new ProductDetails(
                                        "Valid",
                                        "",
                                        Money.of("0"),
                                        f.category.id(),
                                        "ACME",
                                        List.of()),
                                -1));
    }

    private static void editProduct() {
        F f = new F();
        f.loginAdmin();
        f.products.updateProduct(
                f.p.id(),
                new ProductDetails("New", "", Money.of("5"), f.category.id(), "ACME", List.of()));
        eq(f.products.findProduct(f.p.id()).name(), "New");
        invalid(
                () ->
                        f.products.updateProduct(
                                f.p.id(),
                                new ProductDetails(
                                        "Bad",
                                        "",
                                        Money.of("5"),
                                        new CategoryId("MISSING"),
                                        "ACME",
                                        List.of())));
        eq(f.products.findProduct(f.p.id()).name(), "New");
    }

    private static void deactivateProduct() {
        F f = new F();
        Order o = f.paid();
        f.loginAdmin();
        f.products.deactivateProduct(f.p.id());
        f.loginCustomer();
        invalid(() -> f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(1)));
        eq(o.orderLines().get(0).productName(), "Laptop");
    }

    private static void manageOrders() {
        F f = new F();
        f.paid();
        f.carts.addToCart(f.customer.id(), f.p2.id(), new Quantity(1));
        f.orders.placeOrder(f.customer.id(), f.address.id());
        f.loginAdmin();
        eq(f.orders.listAllOrders().size(), 2);
        eq(f.orders.listOrdersByStatus(OrderStatus.PAID).size(), 1);
    }

    private static void stockAtomicity() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(1));
        f.carts.addToCart(f.customer.id(), f.p2.id(), new Quantity(2));
        Order o = f.orders.placeOrder(f.customer.id(), f.address.id());
        f.loginAdmin();
        f.inventory.changeStock(f.p2.id(), -9); // One of the lines is now insufficient.
        f.loginCustomer();
        invalid(() -> f.payments.payOrder(o.id()));
        eq(f.products.findProduct(f.p.id()).stock(), 10);
        eq(f.products.findProduct(f.p2.id()).stock(), 1);
        eq(o.status(), OrderStatus.AWAITING_PAYMENT);
    }

    private static void cartSnapshot() {
        F f = new F();
        Order o = f.pending();
        f.carts.addToCart(f.customer.id(), f.p2.id(), new Quantity(1));
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(1));
        f.payments.payOrder(o.id());
        eq(f.carts.viewCart(f.customer.id()).quantityOf(f.p2.id()), 1);
        eq(f.carts.viewCart(f.customer.id()).quantityOf(f.p.id()), 1);
    }

    private static void addressIdsAfterDeletion() {
        F f = new F();
        Address prev = f.address;
        f.users.removeAddress(f.customer.id(), prev.id());
        Address next = f.users.addAddress(f.customer.id(), addressDetails("New"));
        ok(!next.id().equals(prev.id()), "address ID reused after deletion");
    }

    private static void securePasswordHash() {
        Password a = Password.fromPlainText("someSecret");
        Password b = Password.fromPlainText("someSecret");
        ok(!a.hashedValue().equals(b.hashedValue()), "password salt missing");
        ok(a.matches("someSecret") && !a.matches("wrong"), "password verification failed");
        ok(!a.hashedValue().contains("someSecret"), "plaintext stored");
    }

    private static void orderAmountInvariant() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(2));
        OrderLine line = OrderLine.from(f.carts.viewCart(f.customer.id()).lines().get(0));
        invalid(
                () ->
                        new Order(
                                new OrderId("invalid"),
                                f.customer.id(),
                                ShippingAddress.from(f.address),
                                List.of(line),
                                Money.of("100"),
                                java.time.LocalDateTime.now()));
        Order good =
                new Order(
                        new OrderId("valid"),
                        f.customer.id(),
                        ShippingAddress.from(f.address),
                        List.of(line),
                        Money.of("200"),
                        java.time.LocalDateTime.now());
        eq(good.totalAmount(), Money.of("200"));
    }

    private static void lineValueInvariants() {
        F f = new F();
        invalid(() -> new CartLine(null, new Quantity(1)));
        invalid(() -> new CartLine(f.p, null));
        invalid(() -> new OrderLine(f.p.id(), "  ", "X", Money.of("1"), new Quantity(1)));
        invalid(() -> new OrderLine(f.p.id(), "Name", "  ", Money.of("1"), new Quantity(1)));
    }

    private static void productCreatedAtInvariant() {
        F f = new F();
        invalid(() -> new Product(new ProductId("P-X"), f.p.details(), 1, null));
    }

    private static void reviewCreatedAtInvariant() {
        F f = new F();
        invalid(
                () ->
                        new Review(
                                new ReviewId("R-X"),
                                f.customer.id(),
                                f.p.id(),
                                new Rating(4),
                                "text",
                                null));
    }

    private static void filterValueEquality() {
        F f = new F();
        ProductFilter a =
                ProductFilter.unfiltered()
                        .withCategory(f.category.id())
                        .withPriceRange(Money.of("10"), Money.of("120"));
        ProductFilter b =
                ProductFilter.unfiltered()
                        .withCategory(f.category.id())
                        .withPriceRange(Money.of("10.0"), Money.of("120.00"));
        eq(a, b);
        eq(a.hashCode(), b.hashCode());
    }

    private static void defaultAddressInvariant() {
        F f = new F();
        Address second = f.users.addAddress(f.customer.id(), addressDetails("Second"));
        Address third = f.users.addAddress(f.customer.id(), addressDetails("Third"));
        f.users.removeAddress(f.customer.id(), third.id());
        long activeDefaults =
                f.users.viewProfile(f.customer.id()).addresses().stream()
                        .filter(Address::isDefaultAddress)
                        .count();
        eq(activeDefaults, 1L);
        ok(
                f.users.addressOf(f.customer.id(), f.address.id()).isDefaultAddress(),
                "first remaining address becomes default");
        f.users.updateAddress(f.customer.id(), second.id(), addressDetails("Updated"));
        activeDefaults =
                f.users.viewProfile(f.customer.id()).addresses().stream()
                        .filter(Address::isDefaultAddress)
                        .count();
        eq(activeDefaults, 1L);
        ok(
                f.users.addressOf(f.customer.id(), second.id()).isDefaultAddress(),
                "selected address should be default");
    }

    private static void rejectedLoginClearsSession() {
        F f = new F();
        f.auth.login("client@example.com", "clientpass");
        invalid(() -> f.auth.login("client@example.com", "wrong"));
        ok(f.auth.currentUser().isEmpty(), "rejected login retained an old session");
    }

    private static void successfulPaymentCannotFail() {
        F f = new F();
        Order order = f.paid();
        Payment payment =
                new Payment(
                        new PaymentId("TP-1"),
                        order.id(),
                        order.totalAmount(),
                        "G-1",
                        java.time.LocalDateTime.now());
        payment.markSuccessful();
        invalid(payment::markFailed);
        eq(payment.status(), PaymentStatus.SUCCESSFUL);
    }

    private static void quantityNullGuards() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(1));
        invalid(() -> f.carts.changeQuantity(f.customer.id(), f.p.id(), null));
        invalid(() -> f.carts.viewCart(f.customer.id()).changeQuantity(f.p.id(), null));
        invalid(() -> f.p.hasSufficientStock(null));
    }

    private static void duplicatePaymentReference() {
        F f = new F((id, amount) -> new PaymentOutcome(true, amount, "SAME-REFERENCE"));
        PaymentService payments = f.payments;
        Order first = f.pending();
        eq(payments.payOrder(first.id()).status(), PaymentStatus.SUCCESSFUL);
        Order second = f.pending();
        eq(payments.payOrder(second.id()).status(), PaymentStatus.FAILED);
        eq(f.current(second).status(), OrderStatus.PAYMENT_FAILED);
        eq(f.products.findProduct(f.p.id()).stock(), 8);
    }

    private static void commentWithoutRating() {
        F f = new F();
        f.paid();
        Review review = f.reviews.addReview(f.customer.id(), f.p.id(), null, "Good product");
        eq(review.commentText(), "Good product");
        ok(review.rating() == null, "comment-only review must not invent a rating");
        eq(f.products.findProduct(f.p.id()).averageRating(), 0.0);
        invalid(() -> f.reviews.addReview(f.customer.id(), f.p.id(), null, " "));
    }

    private static void passwordRecoveryProof() {
        F f = new F();
        String code = f.auth.createRecoveryCode(f.customer.id(), "clientpass");
        invalid(() -> f.auth.resetPassword("client@example.com", "wrong", "stolen"));
        eq(f.auth.login("client@example.com", "clientpass").id(), f.customer.id());
        f.auth.resetPassword("client@example.com", code, "newpass");
        ok(f.auth.currentUser().isEmpty(), "password reset must invalidate this account's session");
        eq(f.auth.login("client@example.com", "newpass").id(), f.customer.id());
        invalid(() -> f.auth.createRecoveryCode(f.customer.id(), "newpass"));
        String output =
                captureCli(
                        "1\nrecovery@example.com\n\npass\nNew User\n0\n",
                        () ->
                                new ir.ac.aut.shop.cli.AuthMenu(
                                                new ir.ac.aut.shop.cli.ConsoleIo(), f.auth, f.users)
                                        .showGuestMenu());
        java.util.regex.Matcher codeMatcher =
                java.util.regex.Pattern.compile("[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}")
                        .matcher(output);
        ok(codeMatcher.find(), "registration must deliver a private recovery code");
        String recovered =
                captureCli(
                        "3\nrecovery@example.com\n" + codeMatcher.group() + "\nnewpassword\n0\n",
                        () ->
                                new ir.ac.aut.shop.cli.AuthMenu(
                                                new ir.ac.aut.shop.cli.ConsoleIo(), f.auth, f.users)
                                        .showGuestMenu());
        ok(recovered.contains("رمز عبور با موفقیت بازیابی شد"), "CLI recovery failed");
    }

    private static void defaultAddressDemotion() {
        F f = new F();
        Address second = f.users.addAddress(f.customer.id(), addressDetails("Work"));
        AddressDetails old = second.details();
        f.users.updateAddress(
                f.customer.id(),
                second.id(),
                new AddressDetails(
                        old.recipientName(),
                        old.phoneNumber(),
                        old.country(),
                        old.city(),
                        old.streetAddress(),
                        old.postalCode(),
                        old.title(),
                        false));
        ok(
                !f.users.addressOf(f.customer.id(), second.id()).isDefaultAddress()
                        && f.users.addressOf(f.customer.id(), f.address.id()).isDefaultAddress(),
                "default demotion ignored");
    }

    private static void cliDetailsAndImages() {
        F f = new F();
        f.loginAdmin();
        captureCli(
                "3\nP-1\nUpdated\nupdated description\n100\nC-1\nACME\n\n"
                        + "2\nNew\ndesc\n10\nC-1\nACME\nx.png | y.png\n4\n0\n",
                () ->
                        new ir.ac.aut.shop.cli.AdminMenu(
                                        new ir.ac.aut.shop.cli.ConsoleIo(),
                                        f.auth,
                                        f.categories,
                                        f.products,
                                        f.orders,
                                        f.inventory)
                                .show());
        eq(f.products.findProduct(f.p.id()).imageUrls(), List.of("x.png"));
        eq(f.products.findProduct(new ProductId("P-3")).imageUrls(), List.of("x.png", "y.png"));
        String output =
                captureCli(
                        "6\nP-1\n0\n",
                        () ->
                                new ir.ac.aut.shop.cli.CatalogMenu(
                                                new ir.ac.aut.shop.cli.ConsoleIo(),
                                                f.categories,
                                                f.products,
                                                f.reviews)
                                        .show());
        ok(
                output.contains("دسته‌بندی: Gadgets") && output.contains("تصاویر: x.png"),
                "product details omitted category or images");
        captureCli(
                "3\nP-1\nUpdated\ndesc\n100\nC-1\nACME\n-\n0\n",
                () ->
                        new ir.ac.aut.shop.cli.AdminMenu(
                                        new ir.ac.aut.shop.cli.ConsoleIo(),
                                        f.auth,
                                        f.categories,
                                        f.products,
                                        f.orders,
                                        f.inventory)
                                .show());
        eq(f.products.findProduct(f.p.id()).imageUrls(), List.of());
    }

    private static void cliCommentOnly() {
        F f = new F();
        f.paid();
        String output =
                captureCli(
                        "2\nP-1\n\nNice product\n1\nP-1\n0\n",
                        () ->
                                new ir.ac.aut.shop.cli.ReviewMenu(
                                                new ir.ac.aut.shop.cli.ConsoleIo(),
                                                f.products,
                                                f.reviews)
                                        .show(f.customer));
        ok(
                output.contains("بدون امتیاز") && output.contains("Nice product"),
                "comment-only review failed in CLI");
        eq(f.products.findProduct(f.p.id()).averageRating(), 0.0);
    }

    private static void cliEof() {
        String output = captureCli("", () -> OnlineShopApplication.main(new String[0]));
        ok(output.contains("ورودی پایان یافت"), "EOF did not exit gracefully");
        output =
                captureCli(
                        "2\nadmin@shop.ir\nadmin123\n7\n2\nunfinished\n",
                        () -> OnlineShopApplication.main(new String[0]));
        ok(output.contains("ورودی پایان یافت"), "EOF inside a form was swallowed");
    }

    private static void cliAuthorization() {
        String output =
                captureCli(
                        "1\ncli@example.com\n\npass\nUser\n"
                                + "2\ncli@example.com\npass\n7\n8\n0\n",
                        () -> OnlineShopApplication.main(new String[0]));
        ok(
                output.contains("گزینه انتخابی معتبر نیست")
                        && !output.contains("=== پنل مدیریت ==="),
                "customer entered admin panel");
        F f = new F();
        f.auth.logout();
        try {
            new ir.ac.aut.shop.cli.AdminMenu(
                            new ir.ac.aut.shop.cli.ConsoleIo(),
                            f.auth,
                            f.categories,
                            f.products,
                            f.orders,
                            f.inventory)
                    .show();
            throw new AssertionError("guest entered admin panel");
        } catch (SecurityException expected) {
            ok(f.auth.currentUser().isEmpty(), "guest authorization changed the session");
        }
    }

    private static void serviceAuthorization() {
        F f = new F();
        Order order = f.pending();
        invalid(f.orders::listAllOrders);
        invalid(() -> f.orders.listOrdersByStatus(OrderStatus.AWAITING_PAYMENT));
        invalid(() -> f.inventory.viewStock(f.p.id()));
        invalid(() -> f.inventory.changeStock(f.p.id(), -1));
        invalid(() -> f.products.createProduct(f.p.details(), 5));
        invalid(() -> f.products.updateProduct(f.p.id(), f.p.details()));
        invalid(() -> f.products.deactivateProduct(f.p.id()));
        invalid(
                () ->
                        f.users.register(
                                new EmailAddress("fake@example.com"),
                                null,
                                Password.fromPlainText("fakepass"),
                                "Fake admin",
                                UserRole.ADMIN));

        f.loginStranger();
        invalid(() -> f.carts.viewCart(f.customer.id()));
        invalid(() -> f.carts.changeQuantity(f.customer.id(), f.p.id(), new Quantity(1)));
        invalid(() -> f.carts.removeProduct(f.customer.id(), f.p.id()));
        invalid(() -> f.carts.clearCart(f.customer.id()));
        invalid(() -> f.orders.viewOrderDetails(f.customer.id(), order.id()));
        invalid(() -> f.orders.finalAmountOf(order.id()));
        invalid(() -> f.payments.payOrder(order.id()));
        invalid(() -> f.users.changePassword(f.customer.id(), Password.fromPlainText("changed")));
        invalid(() -> f.auth.createRecoveryCode(f.customer.id(), "wrong"));

        f.auth.logout();
        invalid(() -> f.carts.viewCart(f.customer.id()));
        invalid(() -> f.payments.payOrder(order.id()));
        f.loginCustomer();
        eq(f.carts.viewCart(f.customer.id()).quantityOf(f.p.id()), 2);
        eq(f.current(order).status(), OrderStatus.AWAITING_PAYMENT);
    }

    private static void paymentTransition() {
        F f = new F();
        Order order = f.pending();
        Order detachedPaidOrder = order.withPaidStatus();
        eq(detachedPaidOrder.status(), OrderStatus.PAID);
        eq(f.current(order).status(), OrderStatus.AWAITING_PAYMENT);
        invalid(() -> f.reviews.addReview(f.customer.id(), f.p.id(), null, "Unpaid"));

        f.loginStranger();
        invalid(() -> f.payments.payOrder(order.id()));
        f.loginCustomer();
        eq(f.payments.payOrder(order.id()).status(), PaymentStatus.SUCCESSFUL);
        eq(f.current(order).status(), OrderStatus.PAID);
        eq(f.products.findProduct(f.p.id()).stock(), 8);
        invalid(() -> f.payments.payOrder(order.id()));
    }

    private static void detachedState() {
        F f = new F();
        f.carts.addToCart(f.customer.id(), f.p.id(), new Quantity(2));
        Cart cart = f.carts.viewCart(f.customer.id());
        cart.lines().getFirst().product().changeStock(99);
        cart.clear();
        f.products.findProduct(f.p.id()).deactivate();
        eq(f.carts.viewCart(f.customer.id()).quantityOf(f.p.id()), 2);
        eq(f.products.findProduct(f.p.id()).stock(), 10);
        ok(f.products.findProduct(f.p.id()).isActive(), "catalog product was changed");

        User profile = f.users.viewProfile(f.customer.id());
        profile.addresses().getFirst().markAsNonDefault();
        f.users.addressOf(f.customer.id(), f.address.id()).markAsNonDefault();
        ok(
                f.users.addressOf(f.customer.id(), f.address.id()).isDefaultAddress(),
                "stored address was changed");
        ok(!profile.passwordMatches("clientpass"), "profile exposed its password verifier");
    }

    private static String captureCli(String input, Runnable action) {
        java.io.InputStream previousInput = System.in;
        java.io.PrintStream previousOutput = System.out;
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        try {
            System.setIn(
                    new java.io.ByteArrayInputStream(
                            input.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            System.setOut(
                    new java.io.PrintStream(output, true, java.nio.charset.StandardCharsets.UTF_8));
            action.run();
            return output.toString(java.nio.charset.StandardCharsets.UTF_8);
        } finally {
            System.setIn(previousInput);
            System.setOut(previousOutput);
        }
    }

    private static void localeIndependentIdentifiers() {
        java.util.Locale previous = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.forLanguageTag("tr-TR"));
            F f = new F();
            eq(new EmailAddress("CLIENT@EXAMPLE.COM"), new EmailAddress("client@example.com"));
            eq(f.auth.login("CLIENT@EXAMPLE.COM", "clientpass").id(), f.customer.id());
            eq(f.products.searchProducts("OPTICAL").size(), 1);
        } finally {
            java.util.Locale.setDefault(previous);
        }
    }
}
