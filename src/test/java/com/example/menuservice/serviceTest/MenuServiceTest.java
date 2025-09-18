package com.example.menuservice.serviceTest;

import com.example.menuservice.dto.MenuItemEvent;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.repository.MenuItemRepository;
import com.example.menuservice.service.MenuService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @Mock
    private KafkaTemplate<String, MenuItemEvent> kafkaTemplate;

    @InjectMocks
    private MenuService menuService;

    private MenuItem testMenuItem;

    @BeforeEach
    void setUp() {
        testMenuItem = new MenuItem();
        testMenuItem.setId(1L);
        testMenuItem.setName("Test Pizza");
        testMenuItem.setPrice(BigDecimal.valueOf(15.99));
        testMenuItem.setAvailable(true);
    }

    @Test
    void getAllMenuItems_ShouldReturnAllItems() {
        // Given
        List<MenuItem> expectedItems = Arrays.asList(testMenuItem);
        when(menuItemRepository.findAll()).thenReturn(expectedItems);

        // When
        List<MenuItem> actualItems = menuService.getAllMenuItems();

        // Then
        assertEquals(expectedItems, actualItems);
        verify(menuItemRepository).findAll();
    }

    @Test
    void getMenuItemById_WhenExists_ShouldReturnItem() {
        // Given
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(testMenuItem));

        // When
        Optional<MenuItem> result = menuService.getMenuItemById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testMenuItem, result.get());
    }

    @Test
    void createMenuItem_ShouldSaveAndSendEvent() {
        // Given
        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(testMenuItem);

        // When
        MenuItem result = menuService.createMenuItem(testMenuItem);

        // Then
        assertEquals(testMenuItem, result);
        verify(menuItemRepository).save(testMenuItem);
        verify(kafkaTemplate).send(eq("menu-events"), any(MenuItemEvent.class));
    }

    @Test
    void deleteMenuItem_WhenExists_ShouldDeleteAndSendEvent() {
        // Given
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(testMenuItem));

        // When
        menuService.deleteMenuItem(1L);

        // Then
        verify(menuItemRepository).delete(testMenuItem);
        verify(kafkaTemplate).send(eq("menu-events"), any(MenuItemEvent.class));
    }

    @Test
    void deleteMenuItem_WhenNotExists_ShouldThrowException() {
        // Given
        when(menuItemRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> menuService.deleteMenuItem(1L));
    }
}
