package com.example.menuservice.controller;


import com.example.menuservice.entity.Category;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class MenuGraphQLController {

    private final MenuService menuService;

    @QueryMapping
    public List<MenuItem> menuItems() {
        return menuService.getAllMenuItems();
    }

    @QueryMapping
    public List<MenuItem> availableMenuItems() {
        return menuService.getAvailableMenuItems();
    }

    @QueryMapping
    public MenuItem menuItem(@Argument Long id) {
        return menuService.getMenuItemById(id).orElse(null);
    }

    @QueryMapping
    public List<MenuItem> menuItemsByCategory(@Argument Long categoryId) {
        return menuService.getMenuItemsByCategory(categoryId);
    }

    @QueryMapping
    public List<Category> categories() {
        return menuService.getAllCategories();
    }

    @QueryMapping
    public Category category(@Argument Long id) {
        return menuService.getCategoryById(id).orElse(null);
    }

    @MutationMapping
    public MenuItem createMenuItem(@Argument String name,
                                   @Argument String description,
                                   @Argument Double price,
                                   @Argument Boolean available,
                                   @Argument String imageUrl,
                                   @Argument Long categoryId) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName(name);
        menuItem.setDescription(description);
        menuItem.setPrice(java.math.BigDecimal.valueOf(price));
        menuItem.setAvailable(available != null ? available : true);
        menuItem.setImageUrl(imageUrl);

        if (categoryId != null) {
            Category category = menuService.getCategoryById(categoryId).orElse(null);
            menuItem.setCategory(category);
        }

        return menuService.createMenuItem(menuItem);
    }

    @MutationMapping
    public MenuItem updateMenuItem(@Argument Long id,
                                   @Argument String name,
                                   @Argument String description,
                                   @Argument Double price,
                                   @Argument Boolean available,
                                   @Argument String imageUrl,
                                   @Argument Long categoryId) {
        MenuItem menuItem = new MenuItem();
        menuItem.setName(name);
        menuItem.setDescription(description);
        if (price != null) {
            menuItem.setPrice(java.math.BigDecimal.valueOf(price));
        }
        menuItem.setAvailable(available);
        menuItem.setImageUrl(imageUrl);

        if (categoryId != null) {
            Category category = menuService.getCategoryById(categoryId).orElse(null);
            menuItem.setCategory(category);
        }

        return menuService.updateMenuItem(id, menuItem);
    }

    @MutationMapping
    public Boolean deleteMenuItem(@Argument Long id) {
        try {
            menuService.deleteMenuItem(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    @MutationMapping
    public Category createCategory(@Argument String name, @Argument String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return menuService.createCategory(category);
    }
}