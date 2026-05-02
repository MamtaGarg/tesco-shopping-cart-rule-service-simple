package com.tesco.cart.controller;

import com.tesco.cart.engine.RestrictionRuleEngine;
import com.tesco.cart.model.CartItem;
import com.tesco.cart.model.CartRestrictionResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final RestrictionRuleEngine ruleEngine;

    public CartController(RestrictionRuleEngine ruleEngine) {
        this.ruleEngine = ruleEngine;
    }

    @PostMapping("/check-restrictions")
    public CartRestrictionResponse checkRestrictions(@RequestBody List<CartItem> cartItems) {
        return ruleEngine.evaluate(cartItems);
    }
}
