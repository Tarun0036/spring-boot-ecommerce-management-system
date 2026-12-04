
package com.amal.ecommerce.service;

import com.amal.ecommerce.dto.ProductRequestDTO;
import com.amal.ecommerce.dto.ProductResponseDTO;
import com.amal.ecommerce.entity.Category;
import com.amal.ecommerce.entity.Product;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.repository.CategoryRepository;
import com.amal.ecommerce.repository.ProductRepository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    // ------------------------------------------------
    // GET PRODUCT BY ID
    // ------------------------------------------------

    @Test
    void getProductById_ShouldReturnProduct_WhenProductExists() {

        Product product = createProduct(1L, "Samsung S25 Ultra",
                "85000", 1, createCategory());

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponseDTO response = productService.getProductById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Samsung S25 Ultra", response.getName());
        assertEquals(new BigDecimal("85000"), response.getPrice());

        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_ShouldThrowException_WhenProductDoesNotExist() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.getProductById(999L));

        verify(productRepository).findById(999L);
    }

    // ------------------------------------------------
    // CREATE PRODUCT
    // ------------------------------------------------

    @Test
    void createProduct_ShouldReturnProduct_WhenValidRequestIsProvided() {

        ProductRequestDTO requestDTO = createRequest(3L);

        Category category = createCategory();

        when(categoryRepository.findById(3L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO response =
                productService.createProduct(requestDTO);

        assertNotNull(response);
        assertEquals("OnePlus 13", response.getName());
        assertEquals(new BigDecimal("65000"), response.getPrice());
        assertEquals(5, response.getQuantity());
        assertEquals(3L, response.getCategoryId());
        assertEquals("Mobiles", response.getCategoryName());
        assertTrue(response.getActive());

        verify(categoryRepository).findById(3L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_ShouldThrowException_WhenCategoryDoesNotExist() {

        ProductRequestDTO requestDTO = createRequest(999L);

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.createProduct(requestDTO));

        verify(categoryRepository).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    // ------------------------------------------------
    // UPDATE PRODUCT
    // ------------------------------------------------

    @Test
    void updateProduct_ShouldReturnUpdatedProduct_WhenProductExists() {

        Category category = createCategory();

        Product existingProduct = createProduct(
                1L, "Samsung S25 Ultra", "85000", 2, category);

        ProductRequestDTO requestDTO = new ProductRequestDTO();
        requestDTO.setName("Samsung S25 Ultra");
        requestDTO.setDescription("Updated flagship smartphone");
        requestDTO.setPrice(new BigDecimal("90000"));
        requestDTO.setQuantity(5);
        requestDTO.setCategoryId(3L);
        requestDTO.setActive(true);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(categoryRepository.findById(3L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO response =
                productService.updateProduct(1L, requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Samsung S25 Ultra", response.getName());
        assertEquals("Updated flagship smartphone", response.getDescription());
        assertEquals(new BigDecimal("90000"), response.getPrice());
        assertEquals(5, response.getQuantity());
        assertEquals(3L, response.getCategoryId());
        assertEquals("Mobiles", response.getCategoryName());
        assertTrue(response.getActive());

        verify(productRepository).findById(1L);
        verify(categoryRepository).findById(3L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateProduct_ShouldThrowException_WhenProductDoesNotExist() {

        ProductRequestDTO requestDTO = createRequest(3L);

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.updateProduct(999L, requestDTO));

        verify(productRepository).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_ShouldThrowException_WhenCategoryDoesNotExist() {

        Product existingProduct = new Product();
        existingProduct.setId(1L);

        ProductRequestDTO requestDTO = createRequest(999L);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> productService.updateProduct(1L, requestDTO));

        verify(productRepository).findById(1L);
        verify(categoryRepository).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    // ------------------------------------------------
    // DELETE PRODUCT
    // ------------------------------------------------

    @Test
    void deleteProduct_ShouldDeleteProduct_WhenProductExists() {

        Product product = new Product();
        product.setId(1L);
        product.setName("Samsung S25 Ultra");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).findById(1L);
        verify(productRepository).delete(product);
    }

    @Test
    void deleteProduct_ShouldThrowException_WhenProductDoesNotExist() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.deleteProduct(999L));

        verify(productRepository).findById(999L);
        verify(productRepository, never()).delete(any(Product.class));
    }

    // ------------------------------------------------
    // GET ALL PRODUCTS
    // ------------------------------------------------

    @Test
    void getAllProducts_ShouldReturnPaginatedProducts() {

        Category category = createCategory();

        Product product1 = createProduct(
                1L, "Samsung S25 Ultra", "85000", 2, category);

        Product product2 = createProduct(
                2L, "OnePlus 13", "65000", 5, category);

        Page<Product> productPage =
                new PageImpl<>(List.of(product1, product2));

        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(productPage);

        Page<ProductResponseDTO> response =
                productService.getAllProducts(0, 5, "id", "asc");

        assertNotNull(response);
        assertEquals(2, response.getContent().size());
        assertEquals(2, response.getTotalElements());
        assertEquals("Samsung S25 Ultra",
                response.getContent().get(0).getName());
        assertEquals("OnePlus 13",
                response.getContent().get(1).getName());

        verify(productRepository).findAll(any(Pageable.class));
    }


    @Test
    void getAllProducts_ShouldUseDescendingSort() {

        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(Page.empty());

        productService.getAllProducts(0, 5, "id", "desc");

        verify(productRepository).findAll(
                argThat((Pageable pageable) ->
                        pageable.getSort().getOrderFor("id") != null
                                && pageable.getSort().getOrderFor("id")
                                .getDirection() == Sort.Direction.DESC)
        );
    }


    // ------------------------------------------------
    // SEARCH PRODUCTS
    // ------------------------------------------------

    @Test
    void searchProductsByName_ShouldReturnMatchingProducts() {

        Category category = createCategory();

        Product product = createProduct(
                1L, "Samsung S25 Ultra", "85000", 2, category);

        Page<Product> productPage =
                new PageImpl<>(List.of(product));

        when(productRepository.findByNameContainingIgnoreCase(
                eq("Samsung"), any(Pageable.class)))
                .thenReturn(productPage);

        Page<ProductResponseDTO> response =
                productService.searchProductByName(
                        "Samsung", 0, 5, "id", "asc");

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals("Samsung S25 Ultra",
                response.getContent().get(0).getName());
        assertEquals(1, response.getTotalElements());

        verify(productRepository).findByNameContainingIgnoreCase(
                eq("Samsung"), any(Pageable.class));
    }

    @Test
    void searchProductByName_ShouldUseDescendingSort() {

        when(productRepository.findByNameContainingIgnoreCase(
                eq("Samsung"), any(Pageable.class)))
                .thenReturn(Page.empty());

        productService.searchProductByName(
                "Samsung", 0, 5, "id", "desc");

        verify(productRepository).findByNameContainingIgnoreCase(
                eq("Samsung"),
                argThat(pageable ->
                        pageable.getSort().getOrderFor("id") != null
                                && pageable.getSort().getOrderFor("id")
                                .getDirection() == Sort.Direction.DESC));
    }

    // ------------------------------------------------
    // FILTER PRODUCTS BY PRICE
    // ------------------------------------------------

    @Test
    void filterProductsByPrice_ShouldReturnProductsWithinRange() {

        Category category = createCategory();

        Product product = createProduct(
                1L, "Samsung S25 Ultra", "85000", 2, category);

        Page<Product> productPage =
                new PageImpl<>(List.of(product));

        when(productRepository.findByPriceBetween(
                eq(new BigDecimal("50000")),
                eq(new BigDecimal("100000")),
                any(Pageable.class)))
                .thenReturn(productPage);

        Page<ProductResponseDTO> response =
                productService.filterProductsByPrice(
                        new BigDecimal("50000"),
                        new BigDecimal("100000"),
                        0, 5, "id", "asc");

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals("Samsung S25 Ultra",
                response.getContent().get(0).getName());
        assertEquals(new BigDecimal("85000"),
                response.getContent().get(0).getPrice());
        assertEquals(1, response.getTotalElements());

        verify(productRepository).findByPriceBetween(
                eq(new BigDecimal("50000")),
                eq(new BigDecimal("100000")),
                any(Pageable.class));
    }

    @Test
    void filterProductsByPrice_ShouldUseDescendingSort() {

        when(productRepository.findByPriceBetween(
                any(BigDecimal.class),
                any(BigDecimal.class),
                any(Pageable.class)))
                .thenReturn(Page.empty());

        productService.filterProductsByPrice(
                BigDecimal.valueOf(50000),
                BigDecimal.valueOf(100000),
                0, 5, "id", "desc");

        verify(productRepository).findByPriceBetween(
                any(BigDecimal.class),
                any(BigDecimal.class),
                argThat(pageable ->
                        pageable.getSort().getOrderFor("id") != null
                                && pageable.getSort().getOrderFor("id")
                                .getDirection() == Sort.Direction.DESC));
    }

    // ------------------------------------------------
    // PRODUCTS BY CATEGORY
    // ------------------------------------------------

    @Test
    void getProductsByCategory_ShouldReturnProducts_WhenCategoryExists() {

        Category category = createCategory();

        Product product = createProduct(
                1L, "Samsung S25 Ultra", "85000", 2, category);

        Page<Product> productPage =
                new PageImpl<>(List.of(product));

        when(productRepository.findByCategoryId(
                eq(3L), any(Pageable.class)))
                .thenReturn(productPage);

        Page<ProductResponseDTO> response =
                productService.getProductsByCategory(
                        3L, 0, 5, "id", "asc");

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals("Samsung S25 Ultra",
                response.getContent().get(0).getName());
        assertEquals(3L, response.getContent().get(0).getCategoryId());
        assertEquals("Mobiles",
                response.getContent().get(0).getCategoryName());
        assertEquals(1, response.getTotalElements());

        verify(productRepository).findByCategoryId(
                eq(3L), any(Pageable.class));
    }

    @Test
    void getProductsByCategory_ShouldUseDescendingSort() {

        when(productRepository.findByCategoryId(
                eq(3L), any(Pageable.class)))
                .thenReturn(Page.empty());

        productService.getProductsByCategory(
                3L, 0, 5, "id", "desc");

        verify(productRepository).findByCategoryId(
                eq(3L),
                argThat(pageable ->
                        pageable.getSort().getOrderFor("id") != null
                                && pageable.getSort().getOrderFor("id")
                                .getDirection() == Sort.Direction.DESC));
    }

    // ------------------------------------------------
    // DYNAMIC PRODUCT FILTERS
    // ------------------------------------------------

    @Test
    void filterProducts_ShouldReturnMatchingProducts_WhenFiltersAreProvided() {

        Category category = createCategory();

        Product product = createProduct(
                1L, "Samsung S25 Ultra", "85000", 2, category);

        Page<Product> productPage =
                new PageImpl<>(List.of(product));

        when(productRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<Product>>any(),
                any(Pageable.class)))
                .thenReturn(productPage);

        Page<ProductResponseDTO> response =
                productService.filterProducts(
                        "Samsung",
                        new BigDecimal("50000"),
                        new BigDecimal("100000"),
                        3L,
                        0, 5, "id", "asc");

        assertNotNull(response);
        assertEquals(1, response.getContent().size());

        ProductResponseDTO result = response.getContent().get(0);

        assertEquals("Samsung S25 Ultra", result.getName());
        assertEquals(new BigDecimal("85000"), result.getPrice());
        assertEquals(3L, result.getCategoryId());
        assertEquals("Mobiles", result.getCategoryName());
        assertEquals(1, response.getTotalElements());

        verify(productRepository).findAll(
                org.mockito.ArgumentMatchers.<Specification<Product>>any(),
                any(Pageable.class));
    }

    @Test
    void filterProducts_ShouldHandleBlankNameAndNullFilters() {

        when(productRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<Product>>any(),
                any(Pageable.class)))
                .thenReturn(Page.empty());

        productService.filterProducts(
                "   ", null, null, null,
                0, 5, "id", "asc");

        verify(productRepository).findAll(
                org.mockito.ArgumentMatchers.<Specification<Product>>any(),
                any(Pageable.class));
    }


    @Test
    void filterProducts_ShouldUseDescendingSort() {

        when(productRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<Product>>any(),
                any(Pageable.class)))
                .thenReturn(Page.empty());

        productService.filterProducts(
                null, null, null, null,
                0, 5, "id", "desc");

        verify(productRepository).findAll(
                org.mockito.ArgumentMatchers.<Specification<Product>>any(),
                argThat((Pageable pageable) ->
                        pageable.getSort().getOrderFor("id") != null
                                && pageable.getSort().getOrderFor("id")
                                .getDirection() == Sort.Direction.DESC)
        );
    }


    @Test
    void filterProducts_ShouldEvaluateBaseSpecification() {

        when(productRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<Product>>any(),
                any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Specification<Product> specification =
                            invocation.getArgument(0);

                    Root<Product> root = mock(Root.class);
                    CriteriaQuery<?> query = mock(CriteriaQuery.class);
                    CriteriaBuilder criteriaBuilder =
                            mock(CriteriaBuilder.class);
                    Predicate predicate = mock(Predicate.class);

                    when(criteriaBuilder.conjunction())
                            .thenReturn(predicate);

                    assertSame(predicate,
                            specification.toPredicate(
                                    root, query, criteriaBuilder));

                    return Page.empty();
                });

        productService.filterProducts(
                null, null, null, null,
                0, 5, "id", "asc");

        verify(productRepository).findAll(
                org.mockito.ArgumentMatchers.<Specification<Product>>any(),
                any(Pageable.class));
    }

    // ------------------------------------------------
    // TEST DATA HELPERS
    // ------------------------------------------------

    private Category createCategory() {
        Category category = new Category();
        category.setId(3L);
        category.setName("Mobiles");
        return category;
    }

    private Product createProduct(
            Long id,
            String name,
            String price,
            int quantity,
            Category category) {

        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setQuantity(quantity);
        product.setActive(true);
        product.setCategory(category);
        return product;
    }

    private ProductRequestDTO createRequest(Long categoryId) {
        ProductRequestDTO requestDTO = new ProductRequestDTO();
        requestDTO.setName("OnePlus 13");
        requestDTO.setDescription("Flagship smartphone");
        requestDTO.setPrice(new BigDecimal("65000"));
        requestDTO.setQuantity(5);
        requestDTO.setCategoryId(categoryId);
        requestDTO.setActive(true);
        return requestDTO;
    }
}
