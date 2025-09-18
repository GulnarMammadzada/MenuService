package com.example.menuservice.service;

import com.example.menuservice.dto.MenuItemEvent;
import com.example.menuservice.entity.Category;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.repository.CategoryRepository;
import com.example.menuservice.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;
    private final KafkaTemplate<String, MenuItemEvent> kafkaTemplate;
    private static final String MENU_TOPIC = "menu-events";

    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findAll();
    }

    public List<MenuItem> getAvailableMenuItems() {
        return menuItemRepository.findByAvailableTrue();
    }

    public Optional<MenuItem> getMenuItemById(Long id) {
        return menuItemRepository.findById(id);
    }

    public List<MenuItem> getMenuItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryId(categoryId);
    }

    public MenuItem createMenuItem(MenuItem menuItem) {
        MenuItem saved = menuItemRepository.save(menuItem);

        // Kafka event göndərmək
        MenuItemEvent event = new MenuItemEvent(
                "CREATED",
                saved.getId(),
                saved.getName(),
                saved.getPrice(),
                saved.getAvailable()
        );
        kafkaTemplate.send(MENU_TOPIC, event);

        return saved;
    }

    public MenuItem updateMenuItem(Long id, MenuItem menuItem) {
        return menuItemRepository.findById(id)
                .map(existing -> {
                    existing.setName(menuItem.getName());
                    existing.setDescription(menuItem.getDescription());
                    existing.setPrice(menuItem.getPrice());
                    existing.setAvailable(menuItem.getAvailable());
                    existing.setImageUrl(menuItem.getImageUrl());
                    existing.setCategory(menuItem.getCategory());

                    MenuItem updated = menuItemRepository.save(existing);

                    // Kafka event göndərmək
                    MenuItemEvent event = new MenuItemEvent(
                            "UPDATED",
                            updated.getId(),
                            updated.getName(),
                            updated.getPrice(),
                            updated.getAvailable()
                    );
                    kafkaTemplate.send(MENU_TOPIC, event);

                    return updated;
                })
                .orElseThrow(() -> new RuntimeException("MenuItem not found with id: " + id));
    }

    public void deleteMenuItem(Long id) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MenuItem not found with id: " + id));

        menuItemRepository.delete(menuItem);

        // Kafka event göndərmək
        MenuItemEvent event = new MenuItemEvent(
                "DELETED",
                menuItem.getId(),
                menuItem.getName(),
                menuItem.getPrice(),
                menuItem.getAvailable()
        );
        kafkaTemplate.send(MENU_TOPIC, event);
    }

    // Category operations
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }
}
