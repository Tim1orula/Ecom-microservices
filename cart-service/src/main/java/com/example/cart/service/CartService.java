package com.example.cart.service;

import com.example.cart.client.*;
import com.example.cart.dto.request.*;
import com.example.cart.dto.response.*;
import com.example.cart.entity.*;
import com.example.cart.repository.*;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository itemRepository;
    private final CustomerClient customerClient;
    private final InventoryClient inventoryClient;
    private final OrderClient orderClient;

    public CartService(
        CartRepository cartRepository,
        CartItemRepository itemRepository,
        CustomerClient customerClient,
        InventoryClient inventoryClient,
        OrderClient orderClient
    ) {
        this.cartRepository = cartRepository;
        this.itemRepository = itemRepository;
        this.customerClient = customerClient;
        this.inventoryClient = inventoryClient;
        this.orderClient = orderClient;
    }

    @Transactional
public CartResponse getCart(Long customerId) {
    Cart cart = cartRepository
        .findFirstByCustomerIdOrderByCreatedAtDesc(customerId)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "No cart found for customer " + customerId
        ));

    return toResponseWithFreshPrices(cart);
}

    @Transactional
    public CartResponse addItem(Long customerId, AddCartItemRequest request) {
        verifyCustomer(customerId);
        ProductResponse product = getProduct(request.productId());

        Cart cart = cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.ACTIVE)
            .orElseGet(() -> cartRepository.saveAndFlush(new Cart(customerId)));

        CartItem existing = cart.getItems().stream()
            .filter(item -> item.getProductId().equals(request.productId()))
            .findFirst()
            .orElse(null);

        if (existing == null) {
            cart.addItem(new CartItem(product.id(), request.quantity(), product.price()));
        } else {
            existing.setQuantity(existing.getQuantity() + request.quantity());
            existing.setUnitPrice(product.price());
        }

        cartRepository.save(cart);
        return toResponseWithFreshPrices(cart);
    }

    @Transactional
    public CartResponse updateItem(
        Long customerId,
        Long itemId,
        UpdateCartItemRequest request
    ) {
        Cart cart = findActiveCart(customerId);

        CartItem item = itemRepository.findByIdAndCartId(itemId, cart.getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Cart item " + itemId + " not found"
            ));

        item.setQuantity(request.quantity());
        itemRepository.save(item);
        return toResponseWithFreshPrices(cart);
    }

    @Transactional
    public void removeItem(Long customerId, Long itemId) {
        Cart cart = findActiveCart(customerId);

        CartItem item = itemRepository.findByIdAndCartId(itemId, cart.getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Cart item " + itemId + " not found"
            ));

        cart.removeItem(item);
        cartRepository.save(cart);
    }

    @Transactional
    public void clearCart(Long customerId) {
        Cart cart = findActiveCart(customerId);
        cart.clearItems();
        cartRepository.save(cart);
    }

    @Transactional
    public Long checkout(Long customerId) {
        Cart cart = findActiveCart(customerId);
        if (cart.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot checkout an empty cart");
        }
        verifyCustomer(customerId);
        List<CreateOrderRequest.OrderItemRequest> orderItems = cart.getItems().stream()
            .map(item -> new CreateOrderRequest.OrderItemRequest(item.getProductId(), item.getQuantity()))
            .toList();
        try {
            OrderResponse order = orderClient.createOrder(new CreateOrderRequest(customerId, orderItems));
            if (order == null || order.id() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid Order Service response");
            }
            cart.beginCheckout(order.id());
            cartRepository.save(cart);
            return order.id();
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to create order with Order Service");
        }
    }

    private Cart findActiveCart(Long customerId) {
        return cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No active cart found for customer " + customerId
            ));
    }

    private void verifyCustomer(Long customerId) {
        try {
            CustomerResponse customer = customerClient.getCustomer(customerId);

            if (customer == null || customer.id() == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Invalid Customer Service response"
                );
            }

            if (!customer.active()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer is inactive"
                );
            }
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Customer " + customerId + " not found"
            );
        } catch (FeignException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY, "Unable to verify customer with Customer Service"
            );
        }
    }

    private ProductResponse getProduct(Long productId) {
        try {
            ProductResponse product = inventoryClient.getProduct(productId);

            if (product == null || product.id() == null || product.price() == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Invalid Inventory Service response"
                );
            }

            return product;
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Product " + productId + " not found"
            );
        } catch (FeignException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY, "Unable to retrieve product " + productId
            );
        }
    }

    /*
     * Inventory Service is the source of truth. Each response refreshes every
     * item's cached price and uses that same product response for its name.
     */
    private CartResponse toResponseWithFreshPrices(Cart cart) {
        List<CartItemResponse> itemResponses = new ArrayList<>();
        int totalItems = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            ProductResponse product = getProduct(item.getProductId());
            item.setUnitPrice(product.price());

            BigDecimal lineTotal = product.price()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

            itemResponses.add(new CartItemResponse(
                item.getId(),
                item.getProductId(),
                product.name(),
                item.getQuantity(),
                product.price(),
                lineTotal,
                item.getCreatedAt(),
                item.getUpdatedAt()
            ));

            totalItems += item.getQuantity();
            totalAmount = totalAmount.add(lineTotal);
        }

        itemRepository.saveAll(cart.getItems());

        return new CartResponse(
            cart.getId(),
            cart.getCustomerId(),
            cart.getStatus(),
            itemResponses,
            totalItems,
            totalAmount,
            cart.getCreatedAt(),
            cart.getUpdatedAt()
        );
    }
}
