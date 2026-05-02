package com.tesco.cart.rule;

import com.tesco.cart.model.CartItem;
import com.tesco.cart.model.RestrictionResult;
import com.tesco.cart.model.RestrictionStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Cannot buy more than {limit} quantity of products in a specific category.
 * Sums quantities across all items in the target category and checks the total.
 */
@Component
public class BulkBuyLimitCategoryRule implements RestrictionRule {

    private static final String RULE_NAME = "BulkBuyLimitCategory";
    private static final int DEFAULT_LIMIT = 5;
    private static final String DEFAULT_CATEGORY = "Paracetamol";

    private final int limit;
    private final String category;

    public BulkBuyLimitCategoryRule() {
        this(DEFAULT_LIMIT, DEFAULT_CATEGORY);
    }

    public BulkBuyLimitCategoryRule(int limit, String category) {
        this.limit = limit;
        this.category = category;
    }

    @Override
    public RestrictionResult evaluate(List<CartItem> cartItems) {
        int totalQty = cartItems.stream()
                .filter(item -> category.equalsIgnoreCase(item.getCategory()))
                .mapToInt(CartItem::getQuantity)
                .sum();

        return new RestrictionResult(RULE_NAME,
                totalQty > limit ? RestrictionStatus.BREACHED : RestrictionStatus.MET);
    }
}
