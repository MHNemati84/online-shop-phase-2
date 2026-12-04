package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.UserId;

/** Answers whether a customer bought a product in a paid order. */
@FunctionalInterface
public interface PurchaseHistory {

    boolean hasPurchased(UserId customerId, ProductId productId);
}
