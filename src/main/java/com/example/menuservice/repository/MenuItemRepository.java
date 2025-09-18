package com.example.menuservice.repository;

import com.example.menuservice.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByCategoryId(Long categoryId);
    List<MenuItem> findByAvailableTrue();

    @Query("SELECT m FROM MenuItem m WHERE m.name ILIKE %:name%")
    List<MenuItem> findByNameContainingIgnoreCase(String name);
}