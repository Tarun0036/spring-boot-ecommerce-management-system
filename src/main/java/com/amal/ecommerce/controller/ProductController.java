package com.amal.ecommerce.controller;

import com.amal.ecommerce.dto.ProductRequestDTO;
import com.amal.ecommerce.dto.ProductResponseDTO;
import com.amal.ecommerce.entity.Product;
import com.amal.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService)
    {
        this.productService = productService;
    }

    //Create Product
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
           @Valid @RequestBody ProductRequestDTO requestDTO) {

        ProductResponseDTO savedProduct = productService.createProduct(requestDTO);

        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    //get all products
    @GetMapping
    public ResponseEntity<Page<ProductResponseDTO>> getAllProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String  sortBy,
            @RequestParam(defaultValue = "asc") String direction)
    {
        Page<ProductResponseDTO> products =
                productService.getAllProducts(page -1 , size, sortBy, direction);
      return   ResponseEntity.ok(products);
    }

    //Get Product by Id
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id)
    {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    //update product by Id
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProdutById(@PathVariable Long id,@Valid @RequestBody ProductRequestDTO requestDTO)
    {
        ProductResponseDTO updatedProduct =
                productService.updateProduct(id, requestDTO);

        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductById(@PathVariable Long id)
    {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponseDTO>> searchProducts(
            @RequestParam String name,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Page<ProductResponseDTO> products =
                productService.searchProductByName(
                        name, page - 1, size, sortBy, direction);

        return ResponseEntity.ok(products);
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<ProductResponseDTO>> filterProducts(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice,
            @RequestParam (defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction)
    {
        Page<ProductResponseDTO> products = productService.filterProductsByPrice(
                minPrice, maxPrice, page - 1, size, sortBy, direction);

        return ResponseEntity.ok(products);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ProductResponseDTO>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Page<ProductResponseDTO> products =
                productService.getProductsByCategory(
                        categoryId, page - 1, size, sortBy, direction);

        return ResponseEntity.ok(products);
    }

    @GetMapping("/advanced-filter")
    public ResponseEntity<Page<ProductResponseDTO>> filterProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction)
    {
        Page<ProductResponseDTO> products =
                productService.filterProducts(
                        name, minPrice, maxPrice, categoryId,
                        page-1, size, sortBy, direction);

        return ResponseEntity.ok(products);
    }
}
