
package com.amal.ecommerce;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.mockStatic;

class EcommerceApplicationTest {

    @Test
    void mainShouldCallSpringApplicationRun() {

        String[] args = {};

        try (MockedStatic<SpringApplication> mocked =
                     mockStatic(SpringApplication.class)) {

            EcommerceApplication.main(args);

            mocked.verify(() ->
                    SpringApplication.run(EcommerceApplication.class, args)
            );
        }
    }
}
