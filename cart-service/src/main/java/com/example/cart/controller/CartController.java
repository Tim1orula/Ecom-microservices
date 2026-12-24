package com.example.cart.controller;

import com.example.cart.dto.request.AddCartItemRequest;
import com.example.cart.dto.request.UpdateCartItemRequest;
import com.example.cart.dto.response.CartResponse;
import com.example.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{customerId}")
    public CartResponse getCart(@PathVariable Long customerId) {
        return cartService.getCart(customerId);
    }

    /*
     * There is deliberately no POST /api/carts endpoint.
     * The first add-item request creates the customer's active cart.
     */
    @PostMapping("/{customerId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse addItem(
        @PathVariable Long customerId,
        @Valid @RequestBody AddCartItemRequest request
    ) {
        return cartService.addItem(customerId, request);
    }

    @PutMapping("/{customerId}/items/{itemId}")
    public CartResponse updateItem(
        @PathVariable Long customerId,
        @PathVariable Long itemId,
        @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return cartService.updateItem(customerId, itemId, request);
    }

    @DeleteMapping("/{customerId}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(
        @PathVariable Long customerId,
        @PathVariable Long itemId
    ) {
        cartService.removeItem(customerId, itemId);
    }

    @PostMapping("/{customerId}/checkout")
    public Map<String, Object> checkout(@PathVariable Long customerId) {
        Long orderId = cartService.checkout(customerId);
        return Map.of("message", "Order created; awaiting order workflow outcome.",
            "orderId", orderId, "cartStatus", "CHECKOUT_PENDING");
    }

    @DeleteMapping("/{customerId}/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearCart(@PathVariable Long customerId) {
        cartService.clearCart(customerId);
    }
}
