package com.micro.service.profileservice;

import com.micro.service.profileservice.support.AbstractPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ProfileServiceApplicationTests extends AbstractPostgresTest {

    @Test
    void contextLoads() {
    }

}
