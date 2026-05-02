package com.tesco.cart.engine;

import com.tesco.cart.model.CartItem;
import com.tesco.cart.model.CartRestrictionResponse;
import com.tesco.cart.model.RestrictionResult;
import com.tesco.cart.model.RestrictionStatus;
import com.tesco.cart.rule.RestrictionRule;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Engine that evaluates all registered restriction rules against a shopping cart.
 * Rules are injected via Spring's dependency injection (Strategy pattern).
 */
@Service
public class RestrictionRuleEngine {

    private final List<RestrictionRule> rules;

    public RestrictionRuleEngine(List<RestrictionRule> rules) {
        this.rules = rules;
    }

    public CartRestrictionResponse evaluate(List<CartItem> cartItems) {
        List<RestrictionResult> results = rules.stream()
                .map(rule -> rule.evaluate(cartItems))
                .toList();

        boolean anyBreached = results.stream()
                .anyMatch(r -> r.getStatus() == RestrictionStatus.BREACHED);

        RestrictionStatus overallStatus = anyBreached
                ? RestrictionStatus.BREACHED
                : RestrictionStatus.MET;

        return new CartRestrictionResponse(overallStatus, results);
    }
}
