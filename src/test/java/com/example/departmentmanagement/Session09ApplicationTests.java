package com.example.departmentmanagement;

import com.example.departmentmanagement.config.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import(TestcontainersConfiguration.class)
class Session09ApplicationTests {

    @Test
    void contextLoads() {
    }

}
