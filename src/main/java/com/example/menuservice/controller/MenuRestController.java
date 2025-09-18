package com.example.menuservice.controller;

import com.example.menuservice.dto.MenuItemDto;
import com.example.menuservice.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/menu-items")
@RequiredArgsConstructor
public class MenuRestController {

    private final MenuService menuService;

    @GetMapping("/{id}")
    public ResponseEntity<MenuItemDto> getMenuItem(@PathVariable Long id) {
        return menuService.getMenuItemById(id)
                .map(menuItem -> {
                    MenuItemDto dto = new MenuItemDto();
                    dto.setId(menuItem.getId());
                    dto.setName(menuItem.getName());
                    dto.setPrice(menuItem.getPrice());
                    dto.setAvailable(menuItem.getAvailable());
                    return ResponseEntity.ok(dto);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
