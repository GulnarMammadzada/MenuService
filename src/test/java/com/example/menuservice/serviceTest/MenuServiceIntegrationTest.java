package com.example.menuservice.serviceTest;


import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.repository.MenuItemRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class MenuServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:latest"));

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Test
    void contextLoads() {
        assertTrue(postgres.isRunning());
        assertTrue(kafka.isRunning());
    }

    @Test
    void saveAndRetrieveMenuItem() {
        // Given
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Integration Test Pizza");
        menuItem.setPrice(BigDecimal.valueOf(12.99));
        menuItem.setAvailable(true);

        // When
        MenuItem saved = menuItemRepository.save(menuItem);
        MenuItem retrieved = menuItemRepository.findById(saved.getId()).orElse(null);

        // Then
        assertNotNull(retrieved);
        assertEquals("Integration Test Pizza", retrieved.getName());
        assertEquals(BigDecimal.valueOf(12.99), retrieved.getPrice());
        assertTrue(retrieved.getAvailable());
    }
}