package com.sliit.restaurantmanagement.repository;

import com.sliit.restaurantmanagement.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
}

