package com.tesco.cart.rule;

import com.tesco.cart.model.CartItem;
import com.tesco.cart.model.RestrictionResult;

import java.util.List;

/**
 * Strategy interface for restriction rules.
 * Each rule implements its own validation logic against the cart items.
 */
public interface RestrictionRule {

    RestrictionResult evaluate(List<CartItem> cartItems);
}
