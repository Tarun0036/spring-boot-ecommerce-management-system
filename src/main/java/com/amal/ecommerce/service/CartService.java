package com.amal.ecommerce.service;

import com.amal.ecommerce.dto.CartItemResponseDTO;
import com.amal.ecommerce.entity.Cart;
import com.amal.ecommerce.entity.CartItem;
import com.amal.ecommerce.entity.Product;
import com.amal.ecommerce.entity.User;
import com.amal.ecommerce.repository.CartItemRepository;
import com.amal.ecommerce.repository.CartRepository;
import com.amal.ecommerce.repository.ProductRepository;
import com.amal.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
public class CartService
{
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository)
    {
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public Cart createCart(Long userId)
    {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {

                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    Cart cart = new Cart();
                    cart.setUser(user);

                    return cartRepository.save(cart);
                });
    }

    public CartItem addToCart(Long userId, Long productId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Cart cart = createCart(userId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElse(new CartItem());

        cartItem.setCart(cart);
        cartItem.setProduct(product);

        int newQuantity = cartItem.getQuantity() == null
                ? quantity
                : cartItem.getQuantity() + quantity;

        if (newQuantity > product.getQuantity()) {
            throw new IllegalArgumentException("Insufficient product stock");
        }

        cartItem.setQuantity(newQuantity);

        return cartItemRepository.save(cartItem);
    }

    public List<CartItemResponseDTO> getCartItems(Long userId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        return cartItemRepository.findByCartId(cart.getId())
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public void removeFromCart(Long userId, Long productId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new RuntimeException("Product not found in cart"));

        cartItemRepository.delete(cartItem);
    }

    public CartItemResponseDTO updateCartQuantity(Long userId, Long productId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new RuntimeException("Product not found in cart"));

        Product product = cartItem.getProduct();

        if (quantity > product.getQuantity()) {
            throw new IllegalArgumentException("Insufficient product stock");
        }

        cartItem.setQuantity(quantity);

        CartItem savedCartItem = cartItemRepository.save(cartItem);

        return convertToDTO(savedCartItem);
    }

    public BigDecimal calculateCartTotal(Long userId) {

        List<CartItemResponseDTO> cartItems = getCartItems(userId);

        return cartItems.stream()
                .map(CartItemResponseDTO::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Cart getCartByUserId(Long userId) {

        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
    }

    public Long getUserIdByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

    private CartItemResponseDTO convertToDTO(CartItem cartItem) {

        BigDecimal price = cartItem.getProduct().getPrice();

        BigDecimal subtotal = price.multiply(
                BigDecimal.valueOf(cartItem.getQuantity())
        );

        return new CartItemResponseDTO(
                cartItem.getProduct().getId(),
                cartItem.getProduct().getName(),
                price,
                cartItem.getQuantity(),
                subtotal
        );
    }

    public void clearCart(Long userId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());

        cartItemRepository.deleteAll(items);
    }

}
