package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.CartItemResponseDTO;
import com.amal.ecommerce.entity.Cart;
import com.amal.ecommerce.entity.CartItem;
import com.amal.ecommerce.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;

@RestController
@RequestMapping("/api/cart")
public class CartController
{
    private final CartService cartService;

    public CartController(CartService cartService)
    {
        this.cartService = cartService;
    }


    @PostMapping("/add")
    public ResponseEntity<CartItemResponseDTO> addToCart(
            Principal principal,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {

        Long userId = cartService.getUserIdByEmail(principal.getName());

        CartItem cartItem = cartService.addToCart(userId, productId, quantity);

        return ResponseEntity.ok(
                new CartItemResponseDTO(
                        cartItem.getProduct().getId(),
                        cartItem.getProduct().getName(),
                        cartItem.getProduct().getPrice(),
                        cartItem.getQuantity(),
                        cartItem.getProduct().getPrice()
                                .multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                )
        );
    }

    @GetMapping
    public ResponseEntity<?> getCart(Principal principal)
    {
        Long userId = cartService.getUserIdByEmail(principal.getName());

        return ResponseEntity.ok(cartService.getCartItems(userId));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<String> removeFromCart(
            Principal principal,
            @PathVariable Long productId) {

        Long userId = cartService.getUserIdByEmail(principal.getName());

        cartService.removeFromCart(userId, productId);

        return ResponseEntity.ok("Product removed from cart successfully");
    }

    @PutMapping("/update/{productId}")
    public ResponseEntity<CartItemResponseDTO> updateCartQuantity(
            Principal principal,
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        Long userId = cartService.getUserIdByEmail(principal.getName());

        CartItemResponseDTO response = cartService.updateCartQuantity(
                userId, productId, quantity);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getCartTotal(Principal principal) {

        Long userId = cartService.getUserIdByEmail(principal.getName());

        BigDecimal total = cartService.calculateCartTotal(userId);

        return ResponseEntity.ok(total);
    }
}
