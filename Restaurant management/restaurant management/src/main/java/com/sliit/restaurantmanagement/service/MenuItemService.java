package com.sliit.restaurantmanagement.service;

import com.sliit.restaurantmanagement.entity.MenuItem;
import com.sliit.restaurantmanagement.exception.ResourceNotFoundException;
import com.sliit.restaurantmanagement.repository.MenuItemRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;

    public MenuItemService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    public List<MenuItem> getAll() {
        return menuItemRepository.findAll();
    }

    public MenuItem getById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + id));
    }

    public MenuItem create(MenuItem item) {
        item.setId(null);
        return menuItemRepository.save(item);
    }

    public MenuItem update(Long id, MenuItem updated) {
        MenuItem existing = getById(id);
        existing.setItemName(updated.getItemName());
        existing.setPrice(updated.getPrice());
        existing.setCategory(updated.getCategory());
        return menuItemRepository.save(existing);
    }

    public void delete(Long id) {
        MenuItem existing = getById(id);
        menuItemRepository.delete(existing);
    }
}

