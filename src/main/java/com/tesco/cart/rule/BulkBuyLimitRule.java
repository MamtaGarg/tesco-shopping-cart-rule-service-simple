package com.tesco.cart.rule;

import com.tesco.cart.model.CartItem;
import com.tesco.cart.model.RestrictionResult;
import com.tesco.cart.model.RestrictionStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Cannot buy more than {limit} quantity of any single product.
 * Checks individual item quantities against the threshold.
 */
@Component
public class BulkBuyLimitRule implements RestrictionRule {

    private static final String RULE_NAME = "BulkBuyLimit";
    private static final int DEFAULT_LIMIT = 10;

    private final int limit;

    public BulkBuyLimitRule() {
        this(DEFAULT_LIMIT);
    }

    public BulkBuyLimitRule(int limit) {
        this.limit = limit;
    }

    @Override
    public RestrictionResult evaluate(List<CartItem> cartItems) {
        boolean breached = cartItems.stream()
                .anyMatch(item -> item.getQuantity() > limit);

        return new RestrictionResult(RULE_NAME,
                breached ? RestrictionStatus.BREACHED : RestrictionStatus.MET);
    }
}
