package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.ProductRequestDTO;
import com.amal.ecommerce.dto.ProductResponseDTO;
import com.amal.ecommerce.exception.GlobalExceptionHandler;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import static org.mockito.Mockito.never;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.mockito.Mockito.doNothing;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest
{
    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getProductById_ShouldReturnProduct_WhenProductExists() throws Exception
    {
        ProductResponseDTO responseDTO = new ProductResponseDTO();

        responseDTO.setId(1L);
        responseDTO.setName("Samsung S25 Ultra");
        responseDTO.setActive(true);
        responseDTO.setDescription("Flagship SmartPhone");
        responseDTO.setCategoryName("Mobiles");
        responseDTO.setQuantity(10);
        responseDTO.setPrice(new BigDecimal("85000"));
        responseDTO.setCategoryId(3L);

        when(productService.getProductById(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Samsung S25 Ultra"))
                .andExpect(jsonPath("$.categoryName").value("Mobiles"));
    }

    @Test
    void getProductById_ShouldReturn404_WhenProductDoesNotExist() throws Exception {

        when(productService.getProductById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Product not found with ID: 999"));

        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Product not found with ID: 999"));
    }

    @Test
    void createProduct_ShouldReturn201_WhenValidRequestIsProvided() throws Exception {

        ProductResponseDTO response = new ProductResponseDTO();
        response.setId(1L);
        response.setName("Samsung S25 Ultra");
        response.setPrice(new BigDecimal("120000"));
        response.setQuantity(10);
        response.setCategoryId(3L);
        response.setCategoryName("Mobiles");
        response.setActive(true);

        when(productService.createProduct(any(ProductRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/products")
                        .contentType("application/json")
                        .content("""
                    {
                        "name": "Samsung S25 Ultra",
                        "description": "Flagship smartphone",
                        "price": 120000,
                        "quantity": 10,
                        "categoryId": 3,
                        "active": true
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Samsung S25 Ultra"));

        verify(productService).createProduct(any(ProductRequestDTO.class));
    }

    @Test
    void createProduct_ShouldReturn400_WhenProductNameIsMissing() throws Exception {

        mockMvc.perform(post("/api/products")
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "",
                                "description": "Test product",
                                "price": 120000,
                                "quantity": 10,
                                "categoryId": 3,
                                "active": true
                            }
                            """))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequestDTO.class));
    }

    @Test
    void updateProduct_ShouldReturn200_WhenProductIsUpdated() throws Exception {

        ProductResponseDTO response = new ProductResponseDTO();
        response.setId(1L);
        response.setName("Samsung S25 Ultra Updated");
        response.setPrice(new BigDecimal("115000"));
        response.setQuantity(15);
        response.setCategoryId(3L);
        response.setCategoryName("Mobiles");
        response.setActive(true);

        when(productService.updateProduct(
                eq(1L), any(ProductRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/products/1")
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "Samsung S25 Ultra Updated",
                                "description": "Updated flagship smartphone",
                                "price": 115000,
                                "quantity": 15,
                                "categoryId": 3,
                                "active": true
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name")
                        .value("Samsung S25 Ultra Updated"))
                .andExpect(jsonPath("$.quantity").value(15));

        verify(productService).updateProduct(
                eq(1L), any(ProductRequestDTO.class));
    }

    @Test
    void deleteProduct_ShouldReturn204_WhenProductIsDeleted() throws Exception {

        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct(1L);
    }

    @Test
    void getAllProducts_ShouldReturnPaginatedProducts() throws Exception {

        ProductResponseDTO product1 = new ProductResponseDTO();
        product1.setId(1L);
        product1.setName("Samsung S25 Ultra");
        product1.setPrice(new BigDecimal("120000"));

        ProductResponseDTO product2 = new ProductResponseDTO();
        product2.setId(2L);
        product2.setName("Dell Inspiron");
        product2.setPrice(new BigDecimal("65000"));

        Page<ProductResponseDTO> productPage =
                new PageImpl<>(
                        List.of(product1, product2),
                        PageRequest.of(0, 5),
                        2
                );

        when(productService.getAllProducts(
                eq(0), eq(5), eq("id"), eq("asc")))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Samsung S25 Ultra"))
                .andExpect(jsonPath("$.content[1].name")
                        .value("Dell Inspiron"))
                .andExpect(jsonPath("$.totalElements").value(2));

        verify(productService).getAllProducts(
                0, 5, "id", "asc");
    }

    @Test
    void searchProductsByName_ShouldReturnMatchingProducts() throws Exception {

        ProductResponseDTO product = new ProductResponseDTO();
        product.setId(1L);
        product.setName("Samsung S25 Ultra");
        product.setPrice(new BigDecimal("120000"));

        Page<ProductResponseDTO> productPage =
                new PageImpl<>(
                        List.of(product),
                        PageRequest.of(0, 5),
                        1
                );

        when(productService.searchProductByName(
                eq("Samsung"), eq(0), eq(5), eq("id"), eq("asc")))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products/search")
                        .param("name", "Samsung")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Samsung S25 Ultra"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(productService).searchProductByName(
                "Samsung", 0, 5, "id", "asc");
    }

    @Test
    void filterProductsByPrice_ShouldReturnProductsWithinRange() throws Exception {

        ProductResponseDTO product = new ProductResponseDTO();
        product.setId(1L);
        product.setName("Samsung S25 Ultra");
        product.setPrice(new BigDecimal("120000"));

        Page<ProductResponseDTO> productPage =
                new PageImpl<>(
                        List.of(product),
                        PageRequest.of(0, 5),
                        1
                );

        when(productService.filterProductsByPrice(
                eq(new BigDecimal("50000")),
                eq(new BigDecimal("150000")),
                eq(0), eq(5), eq("id"), eq("asc")))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products/filter")
                        .param("minPrice", "50000")
                        .param("maxPrice", "150000")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Samsung S25 Ultra"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(productService).filterProductsByPrice(
                new BigDecimal("50000"),
                new BigDecimal("150000"),
                0, 5, "id", "asc");
    }

    @Test
    void getProductsByCategory_ShouldReturnProducts_WhenCategoryExists() throws Exception {

        ProductResponseDTO product = new ProductResponseDTO();
        product.setId(1L);
        product.setName("Samsung S25 Ultra");
        product.setPrice(new BigDecimal("120000"));
        product.setCategoryId(3L);
        product.setCategoryName("Mobiles");

        Page<ProductResponseDTO> productPage =
                new PageImpl<>(
                        List.of(product),
                        PageRequest.of(0, 5),
                        1
                );

        when(productService.getProductsByCategory(
                eq(3L), eq(0), eq(5), eq("id"), eq("asc")))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products/category/3")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].categoryName")
                        .value("Mobiles"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(productService).getProductsByCategory(
                3L, 0, 5, "id", "asc");
    }

    @Test
    void filterProducts_ShouldReturnMatchingProducts_WhenFiltersAreProvided() throws Exception {

        ProductResponseDTO product = new ProductResponseDTO();
        product.setId(1L);
        product.setName("Samsung S25 Ultra");
        product.setPrice(new BigDecimal("120000"));
        product.setCategoryId(3L);
        product.setCategoryName("Mobiles");

        Page<ProductResponseDTO> productPage =
                new PageImpl<>(
                        List.of(product),
                        PageRequest.of(0, 5),
                        1
                );

        when(productService.filterProducts(
                eq("Samsung"),
                eq(new BigDecimal("50000")),
                eq(new BigDecimal("150000")),
                eq(3L),
                eq(0), eq(5), eq("id"), eq("asc")))
                .thenReturn(productPage);

        mockMvc.perform(get("/api/products/advanced-filter")
                        .param("name", "Samsung")
                        .param("minPrice", "50000")
                        .param("maxPrice", "150000")
                        .param("categoryId", "3")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Samsung S25 Ultra"))
                .andExpect(jsonPath("$.content[0].categoryName")
                        .value("Mobiles"));

        verify(productService).filterProducts(
                "Samsung",
                new BigDecimal("50000"),
                new BigDecimal("150000"),
                3L,
                0, 5, "id", "asc");
    }


}
