package com.micro.service.catalogservice;

import com.micro.service.catalogservice.support.AbstractPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class CatalogServiceApplicationTests extends AbstractPostgresTest {

    @Test
    void contextLoads() {
    }
}
