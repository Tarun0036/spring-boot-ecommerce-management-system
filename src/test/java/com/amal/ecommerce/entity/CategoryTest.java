
package com.amal.ecommerce.entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void defaultConstructor_ShouldInitializeProductsList() {
        Category category = new Category();

        assertNotNull(category);
        assertNull(category.getId());
        assertNull(category.getName());
        assertNull(category.getDescription());
        assertNotNull(category.getProduts());
        assertTrue(category.getProduts().isEmpty());
    }

    @Test
    void settersAndGetters_ShouldWorkCorrectly() {
        Category category = new Category();

        category.setId(1L);
        category.setName("Mobiles");
        category.setDescription("Smartphones and mobile devices");

        assertEquals(1L, category.getId());
        assertEquals("Mobiles", category.getName());
        assertEquals("Smartphones and mobile devices",
                category.getDescription());
    }

    @Test
    void setProduts_ShouldAssignProductList() {
        Category category = new Category();

        Product product1 = new Product();
        Product product2 = new Product();

        List<Product> products = new ArrayList<>();
        products.add(product1);
        products.add(product2);

        category.setProduts(products);

        assertSame(products, category.getProduts());
        assertEquals(2, category.getProduts().size());
        assertSame(product1, category.getProduts().get(0));
        assertSame(product2, category.getProduts().get(1));
    }

    @Test
    void setProduts_ShouldAllowEmptyList() {
        Category category = new Category();

        category.setProduts(new ArrayList<>());

        assertNotNull(category.getProduts());
        assertTrue(category.getProduts().isEmpty());
    }
}
