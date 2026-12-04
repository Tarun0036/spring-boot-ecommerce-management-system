package com.amal.ecommerce.service;

import com.amal.ecommerce.dto.ProductRequestDTO;
import com.amal.ecommerce.dto.ProductResponseDTO;
import com.amal.ecommerce.entity.Category;
import com.amal.ecommerce.entity.Product;
import com.amal.ecommerce.exception.ResourceNotFoundException;
import com.amal.ecommerce.repository.CategoryRepository;
import com.amal.ecommerce.repository.ProductRepository;
import com.amal.ecommerce.specification.ProductSpecification;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {


    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository)
    {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    private ProductResponseDTO convertToDTO(Product product) {

        ProductResponseDTO dto = new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryName(product.getCategory().getName());
        dto.setActive(product.getActive());
        dto.setCreatedAt(product.getCreatedAt());

        return dto;
    }

    //to Create Product
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {

        Long categoryId = requestDTO.getCategoryId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + categoryId));

        Product product = new Product();

        product.setName(requestDTO.getName());
        product.setDescription(requestDTO.getDescription());
        product.setPrice(requestDTO.getPrice());
        product.setQuantity(requestDTO.getQuantity());
        product.setCategory(category);
        product.setActive(requestDTO.getActive());

        Product savedProduct = productRepository.save(product);

        return convertToDTO(savedProduct);
    }

    //to get all products
    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getAllProducts(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    //to get product by using product id
    public ProductResponseDTO getProductById(Long id)
    {
        Product product = productRepository.findById(id).
                orElseThrow(()-> new ResourceNotFoundException("Product Not Found with ID: "+id));

        return convertToDTO(product);
    }

    //to update product
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + id));

        existingProduct.setName(requestDTO.getName());
        existingProduct.setDescription(requestDTO.getDescription());
        existingProduct.setPrice(requestDTO.getPrice());
        existingProduct.setQuantity(requestDTO.getQuantity());
        existingProduct.setActive(requestDTO.getActive());

        Long categoryId = requestDTO.getCategoryId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException(
                        "Category not found with ID: " + categoryId));

        existingProduct.setCategory(category);

        Product updatedProduct = productRepository.save(existingProduct);

        return convertToDTO(updatedProduct);
    }

    //to delete product
    public void deleteProduct(Long id)
    {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + id));

        productRepository.delete(existingProduct);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> searchProductByName(String name,
                                                        int page,
                                                        int size,
                                                        String sortBy,
                                                        String direction)
    {
       Sort sort =  direction.equalsIgnoreCase("desc")
                ?Sort.by(sortBy).descending()
                :Sort.by(sortBy).ascending();

       Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> filterProductsByPrice(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction)
    {
        Sort sort = direction.equalsIgnoreCase("desc")
                ?Sort.by(sortBy).descending()
                :Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.findByPriceBetween(minPrice,  maxPrice, pageable)
                .map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getProductsByCategory(
            Long categoryId,
            int page,
            int size,
            String sortBy,
            String direction)
    {
        Sort sort = direction.equalsIgnoreCase("desc")
                ?Sort.by(sortBy).descending()
                :Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.findByCategoryId(categoryId, pageable)
                .map(this::convertToDTO);
    }

    public Page<ProductResponseDTO> filterProducts(
            String name,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long categoryId,
            int page,
            int size,
            String sortBy,
            String direction)
    {
        Specification<Product> specification =
                ((root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction());

        if (name != null && !name.isBlank())
        {
            specification = specification.and(
                    ProductSpecification.hasName(name));
        }

        if (minPrice != null)
        {
            specification = specification.and(
                    ProductSpecification.hasMinPrice(minPrice));
        }

        if (maxPrice != null)
        {
            specification = specification.and(
                    ProductSpecification.hasMaxPrice(maxPrice));
        }

        if (categoryId != null)
        {
            specification = specification.and(
                    ProductSpecification.hascategoryId(categoryId));
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ?Sort.by(sortBy).descending()
                :Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size,sort);

        return productRepository.findAll(specification, pageable).map(this::convertToDTO);
    }
}
