package com.tesco.cart.engine;

import com.tesco.cart.model.CartItem;
import com.tesco.cart.model.CartRestrictionResponse;
import com.tesco.cart.model.RestrictionStatus;
import com.tesco.cart.rule.BulkBuyLimitCategoryRule;
import com.tesco.cart.rule.BulkBuyLimitRule;
import com.tesco.cart.rule.RestrictionRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RestrictionRuleEngineTest {

    private RestrictionRuleEngine engine;

    @BeforeEach
    void setUp() {
        List<RestrictionRule> rules = List.of(
                new BulkBuyLimitRule(10),
                new BulkBuyLimitCategoryRule(5, "Paracetamol")
        );
        engine = new RestrictionRuleEngine(rules);
    }

    @Test
    void givenExampleCart_allRulesMet() {
        List<CartItem> cart = List.of(
                new CartItem(1, "Paracetamol", 3),
                new CartItem(2, "analgesic", 3),
                new CartItem(3, "chocolate", 8),
                new CartItem(4, "Paracetamol", 2)
        );

        CartRestrictionResponse response = engine.evaluate(cart);

        assertEquals(RestrictionStatus.MET, response.getOverallStatus());
        assertEquals(2, response.getResults().size());
        response.getResults().forEach(r ->
                assertEquals(RestrictionStatus.MET, r.getStatus()));
    }

    @Test
    void bulkBuyLimit_breached_whenItemExceedsLimit() {
        List<CartItem> cart = List.of(
                new CartItem(1, "chocolate", 11)
        );

        CartRestrictionResponse response = engine.evaluate(cart);

        assertEquals(RestrictionStatus.BREACHED, response.getOverallStatus());
        assertEquals(RestrictionStatus.BREACHED,
                response.getResults().get(0).getStatus()); // BulkBuyLimit
    }

    @Test
    void bulkBuyLimitCategory_breached_whenCategoryTotalExceedsLimit() {
        List<CartItem> cart = List.of(
                new CartItem(1, "Paracetamol", 3),
                new CartItem(2, "Paracetamol", 3)  // total = 6 > 5
        );

        CartRestrictionResponse response = engine.evaluate(cart);

        assertEquals(RestrictionStatus.BREACHED, response.getOverallStatus());
        assertEquals(RestrictionStatus.MET,
                response.getResults().get(0).getStatus());     // BulkBuyLimit: each item <= 10
        assertEquals(RestrictionStatus.BREACHED,
                response.getResults().get(1).getStatus());     // BulkBuyLimitCategory: 6 > 5
    }

    @Test
    void bulkBuyLimitCategory_met_whenExactlyAtLimit() {
        List<CartItem> cart = List.of(
                new CartItem(1, "Paracetamol", 3),
                new CartItem(2, "Paracetamol", 2)  // total = 5, exactly at limit
        );

        CartRestrictionResponse response = engine.evaluate(cart);

        assertEquals(RestrictionStatus.MET, response.getOverallStatus());
    }

    @Test
    void bulkBuyLimit_met_whenExactlyAtLimit() {
        List<CartItem> cart = List.of(
                new CartItem(1, "chocolate", 10)  // exactly at limit
        );

        CartRestrictionResponse response = engine.evaluate(cart);

        assertEquals(RestrictionStatus.MET, response.getOverallStatus());
    }

    @Test
    void emptyCart_allRulesMet() {
        List<CartItem> cart = List.of();

        CartRestrictionResponse response = engine.evaluate(cart);

        assertEquals(RestrictionStatus.MET, response.getOverallStatus());
    }

    @Test
    void bothRules_breached() {
        List<CartItem> cart = List.of(
                new CartItem(1, "Paracetamol", 12)  // qty>10 AND paracetamol total>5
        );

        CartRestrictionResponse response = engine.evaluate(cart);

        assertEquals(RestrictionStatus.BREACHED, response.getOverallStatus());
        response.getResults().forEach(r ->
                assertEquals(RestrictionStatus.BREACHED, r.getStatus()));
    }

    @Test
    void categoryCheck_isCaseInsensitive() {
        List<CartItem> cart = List.of(
                new CartItem(1, "paracetamol", 3),
                new CartItem(2, "PARACETAMOL", 3)  // total = 6 > 5
        );

        CartRestrictionResponse response = engine.evaluate(cart);

        assertEquals(RestrictionStatus.BREACHED, response.getOverallStatus());
    }
}
