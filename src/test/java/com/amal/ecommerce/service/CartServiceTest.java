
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Cart cart;
    private Product product;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Amal");
        user.setEmail("amal@gmail.com");
        user.setPassword("password123");
        user.setRole("USER");

        cart = new Cart();
        cart.setId(10L);
        cart.setUser(user);

        product = new Product();
        product.setId(100L);
        product.setName("iPhone");
        product.setPrice(new BigDecimal("1000.00"));
        product.setQuantity(10);

        cartItem = new CartItem();
        cartItem.setId(50L);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
    }

    @Test
    void createCartShouldReturnExistingCart() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        Cart result = cartService.createCart(1L);

        assertSame(cart, result);
        verify(userRepository, never()).findById(anyLong());
        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void createCartShouldCreateNewCart() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Cart result = cartService.createCart(1L);

        assertNotNull(result);
        assertSame(user, result.getUser());
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void createCartShouldThrowWhenUserNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.createCart(1L)
        );

        assertEquals("User not found", exception.getMessage());
        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void addToCartShouldAddNewItem() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(10L, 100L))
                .thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItem result = cartService.addToCart(1L, 100L, 3);

        assertEquals(3, result.getQuantity());
        assertSame(cart, result.getCart());
        assertSame(product, result.getProduct());
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void addToCartShouldIncreaseExistingItemQuantity() {
        cartItem.setQuantity(2);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(10L, 100L))
                .thenReturn(Optional.of(cartItem));
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItem result = cartService.addToCart(1L, 100L, 3);

        assertEquals(5, result.getQuantity());
        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void addToCartShouldRejectNullQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.addToCart(1L, 100L, null)
        );

        verifyNoInteractions(cartRepository, productRepository, cartItemRepository);
    }

    @Test
    void addToCartShouldRejectZeroQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.addToCart(1L, 100L, 0)
        );
    }

    @Test
    void addToCartShouldRejectNegativeQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.addToCart(1L, 100L, -1)
        );
    }

    @Test
    void addToCartShouldThrowWhenProductNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(100L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.addToCart(1L, 100L, 1)
        );

        assertEquals("Product not found", exception.getMessage());
    }

    @Test
    void addToCartShouldRejectInsufficientStock() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(10L, 100L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.addToCart(1L, 100L, 11)
        );

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void getCartItemsShouldReturnDTOList() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(10L))
                .thenReturn(List.of(cartItem));

        List<CartItemResponseDTO> result = cartService.getCartItems(1L);

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).productId());
        assertEquals("iPhone", result.get(0).productName());
        assertEquals(new BigDecimal("1000.00"), result.get(0).price());
        assertEquals(2, result.get(0).quantity());
        assertEquals(new BigDecimal("2000.00"), result.get(0).subtotal());
    }

    @Test
    void getCartItemsShouldThrowWhenCartNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.getCartItems(1L)
        );

        assertEquals("Cart not found", exception.getMessage());
    }

    @Test
    void removeFromCartShouldDeleteItem() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(10L, 100L))
                .thenReturn(Optional.of(cartItem));

        cartService.removeFromCart(1L, 100L);

        verify(cartItemRepository).delete(cartItem);
    }

    @Test
    void removeFromCartShouldThrowWhenCartNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> cartService.removeFromCart(1L, 100L)
        );
    }

    @Test
    void removeFromCartShouldThrowWhenItemNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(10L, 100L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.removeFromCart(1L, 100L)
        );

        assertEquals("Product not found in cart", exception.getMessage());
    }

    @Test
    void updateCartQuantityShouldUpdateQuantity() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(10L, 100L))
                .thenReturn(Optional.of(cartItem));
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItemResponseDTO result =
                cartService.updateCartQuantity(1L, 100L, 5);

        assertEquals(5, result.quantity());
        assertEquals(new BigDecimal("5000.00"), result.subtotal());
        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void updateCartQuantityShouldRejectInvalidQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.updateCartQuantity(1L, 100L, 0)
        );
    }

    @Test
    void updateCartQuantityShouldRejectNullQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.updateCartQuantity(1L, 100L, null)
        );
    }

    @Test
    void updateCartQuantityShouldRejectInsufficientStock() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(10L, 100L))
                .thenReturn(Optional.of(cartItem));

        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.updateCartQuantity(1L, 100L, 11)
        );

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void updateCartQuantityShouldThrowWhenCartNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> cartService.updateCartQuantity(1L, 100L, 1)
        );
    }

    @Test
    void updateCartQuantityShouldThrowWhenItemNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(10L, 100L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> cartService.updateCartQuantity(1L, 100L, 1)
        );
    }

    @Test
    void calculateCartTotalShouldReturnSumOfSubtotals() {
        CartItem secondItem = new CartItem();
        Product secondProduct = new Product();
        secondProduct.setId(101L);
        secondProduct.setName("Keyboard");
        secondProduct.setPrice(new BigDecimal("500.00"));
        secondProduct.setQuantity(10);

        secondItem.setCart(cart);
        secondItem.setProduct(secondProduct);
        secondItem.setQuantity(2);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(10L))
                .thenReturn(List.of(cartItem, secondItem));

        BigDecimal total = cartService.calculateCartTotal(1L);

        assertEquals(new BigDecimal("3000.00"), total);
    }

    @Test
    void calculateCartTotalShouldReturnZeroForEmptyCart() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(10L)).thenReturn(List.of());

        BigDecimal total = cartService.calculateCartTotal(1L);

        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    void getCartByUserIdShouldReturnCart() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        Cart result = cartService.getCartByUserId(1L);

        assertSame(cart, result);
    }

    @Test
    void getCartByUserIdShouldThrowWhenCartNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.getCartByUserId(1L)
        );

        assertEquals("Cart not found", exception.getMessage());
    }

    @Test
    void getUserIdByEmailShouldReturnUserId() {
        when(userRepository.findByEmail("amal@gmail.com"))
                .thenReturn(Optional.of(user));

        Long result = cartService.getUserIdByEmail("amal@gmail.com");

        assertEquals(1L, result);
    }

    @Test
    void getUserIdByEmailShouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> cartService.getUserIdByEmail("unknown@gmail.com")
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void clearCartShouldDeleteAllItems() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(10L))
                .thenReturn(List.of(cartItem));

        cartService.clearCart(1L);

        verify(cartItemRepository).deleteAll(List.of(cartItem));
    }

    @Test
    void clearCartShouldThrowWhenCartNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> cartService.clearCart(1L)
        );

        verify(cartItemRepository, never()).deleteAll(anyList());
    }
}
