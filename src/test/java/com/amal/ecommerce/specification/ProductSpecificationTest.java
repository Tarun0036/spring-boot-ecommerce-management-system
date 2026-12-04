
package com.amal.ecommerce.specification;

import com.amal.ecommerce.entity.Product;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductSpecificationTest {

    private Root<Product> root;
    private CriteriaQuery<?> query;
    private CriteriaBuilder criteriaBuilder;

    @BeforeEach
    void setUp() {
        root = mock(Root.class);
        query = mock(CriteriaQuery.class);
        criteriaBuilder = mock(CriteriaBuilder.class);
    }

    @Test
    void hasName_ShouldCreateLikePredicate() {

        Path<String> namePath = mock(Path.class);
        Expression<String> lowerExpression = mock(Expression.class);
        Predicate predicate = mock(Predicate.class);

        doReturn(namePath).when(root).get("name");

        when(criteriaBuilder.lower(namePath))
                .thenReturn(lowerExpression);

        when(criteriaBuilder.like(
                lowerExpression,
                "%iphone%"
        )).thenReturn(predicate);

        Specification<Product> specification =
                ProductSpecification.hasName("iPhone");

        Predicate result = specification.toPredicate(
                root, query, criteriaBuilder
        );

        assertSame(predicate, result);

        verify(root).get("name");
        verify(criteriaBuilder).lower(namePath);
        verify(criteriaBuilder).like(lowerExpression, "%iphone%");
    }

    @Test
    void hasMinPrice_ShouldCreateGreaterThanOrEqualPredicate() {

        BigDecimal minPrice = new BigDecimal("10000");

        Path<BigDecimal> pricePath = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        doReturn(pricePath).when(root).get("price");

        when(criteriaBuilder.greaterThanOrEqualTo(
                pricePath,
                minPrice
        )).thenReturn(predicate);

        Specification<Product> specification =
                ProductSpecification.hasMinPrice(minPrice);

        Predicate result = specification.toPredicate(
                root, query, criteriaBuilder
        );

        assertSame(predicate, result);

        verify(root).get("price");
        verify(criteriaBuilder)
                .greaterThanOrEqualTo(pricePath, minPrice);
    }

    @Test
    void hasMaxPrice_ShouldCreateLessThanOrEqualPredicate() {

        BigDecimal maxPrice = new BigDecimal("50000");

        Path<BigDecimal> pricePath = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        doReturn(pricePath).when(root).get("price");

        when(criteriaBuilder.lessThanOrEqualTo(
                pricePath,
                maxPrice
        )).thenReturn(predicate);

        Specification<Product> specification =
                ProductSpecification.hasMaxPrice(maxPrice);

        Predicate result = specification.toPredicate(
                root, query, criteriaBuilder
        );

        assertSame(predicate, result);

        verify(root).get("price");
        verify(criteriaBuilder)
                .lessThanOrEqualTo(pricePath, maxPrice);
    }

    @Test
    void hascategoryId_ShouldCreateEqualPredicate() {

        Long categoryId = 3L;

        Path<Object> categoryPath = mock(Path.class);
        Path<Long> idPath = mock(Path.class);
        Predicate predicate = mock(Predicate.class);

        doReturn(categoryPath).when(root).get("category");
        doReturn(idPath).when(categoryPath).get("id");

        when(criteriaBuilder.equal(idPath, categoryId))
                .thenReturn(predicate);

        Specification<Product> specification =
                ProductSpecification.hascategoryId(categoryId);

        Predicate result = specification.toPredicate(
                root, query, criteriaBuilder
        );

        assertSame(predicate, result);

        verify(root).get("category");
        verify(categoryPath).get("id");
        verify(criteriaBuilder).equal(idPath, categoryId);
    }

    @Test
    void productSpecification_ShouldInstantiate() {

        ProductSpecification specification =
                new ProductSpecification();

        assertNotNull(specification);
    }
}
