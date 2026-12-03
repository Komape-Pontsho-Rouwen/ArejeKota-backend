package com.pontshocodes.arejekota_backend.service;

import com.pontshocodes.arejekota_backend.dto.MenuItemRequest;
import com.pontshocodes.arejekota_backend.dto.MenuItemResponse;
import com.pontshocodes.arejekota_backend.entity.MenuItem;
import com.pontshocodes.arejekota_backend.entity.Restaurant;
import com.pontshocodes.arejekota_backend.entity.Vendor;
import com.pontshocodes.arejekota_backend.repository.MenuItemRepository;
import com.pontshocodes.arejekota_backend.repository.RestaurantRepository;
import com.pontshocodes.arejekota_backend.repository.VendorRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final VendorRepository vendorRepository;

    public MenuService(MenuItemRepository menuItemRepository,
                       RestaurantRepository restaurantRepository,
                       VendorRepository vendorRepository) {

        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
        this.vendorRepository = vendorRepository;
    }


    @Transactional
    public MenuItemResponse addItem(String workEmail, MenuItemRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (request.getName().length() > 100) {
            throw new IllegalArgumentException("Item name can not be longer than 100 characters.");
        }
        if (request.getDescription() != null && request.getDescription().length() > 500) {
            throw new IllegalArgumentException("Description can not be longer than 500 characters.");
        }
        if (request.getPrice() == null) {
            throw new IllegalArgumentException("Price is required.");
        }
        if (request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        if (request.getCategory() == null || request.getCategory().isBlank()) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (request.getCategory().length() > 50) {
            throw new IllegalArgumentException("Category can not be longer than 50 characters.");
        }
        

        //Finding the restauran
        Restaurant restaurant = getRestaurantOf(workEmail);

        MenuItem item = new MenuItem(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getCategory(),
                restaurant);
            MenuItem savedItem = menuItemRepository.save(item);

        return toResponse(savedItem);
    }

    //private helper class for searching restaurant

    private Restaurant getRestaurantOf(String workEmail){
        Vendor vendor = vendorRepository.findByWorkEmail(workEmail).orElseThrow(()-> new IllegalArgumentException("Vendor not found"));
        return restaurantRepository.findByVendor(vendor).orElseThrow(()-> new IllegalArgumentException("You do not have a restaurant yet"));

    }


    private MenuItemResponse toResponse(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getCategory(),
                item.isAvailable());
    }

    
    // Method to list menu items 

    @Transactional(readOnly = true)

    public List<MenuItemResponse> getMyMenu(String workEmail) {
    Restaurant restaurant = getRestaurantOf(workEmail);

    List<MenuItem> items = menuItemRepository.findByRestaurant(restaurant);
    List<MenuItemResponse> responses = new ArrayList<>();

    for (MenuItem item : items) {
        responses.add(toResponse(item));
    }

    return responses;
}

   // 3. UPDATE ITEM: the vendor edits one item of their own restaurant
@Transactional
public MenuItemResponse updateItem(String workEmail, Long itemId, MenuItemRequest request) {
    if (request.getName() == null || request.getName().isBlank()) {
        throw new IllegalArgumentException("Item name is required.");
    }
    if (request.getName().length() > 100) {
        throw new IllegalArgumentException("Item name can not be longer than 100 characters.");
    }
    if (request.getDescription() != null && request.getDescription().length() > 500) {
        throw new IllegalArgumentException("Description can not be longer than 500 characters.");
    }
    if (request.getPrice() == null) {
        throw new IllegalArgumentException("Price is required.");
    }
    if (request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("Price must be greater than zero.");
    }
    if (request.getCategory() == null || request.getCategory().isBlank()) {
        throw new IllegalArgumentException("Category is required.");
    }
    if (request.getCategory().length() > 50) {
        throw new IllegalArgumentException("Category can not be longer than 50 characters.");
    }

    // Find the item, but only if it belongs to this vendor's restaurant (helper below)
    MenuItem item = getOwnedItem(workEmail, itemId);

    item.setName(request.getName());
    item.setDescription(request.getDescription());
    item.setPrice(request.getPrice());
    item.setCategory(request.getCategory());

    MenuItem savedItem = menuItemRepository.save(item);

    return toResponse(savedItem);
}

// HELPER for updateItem: finds an item only inside the vendor's own restaurant
private MenuItem getOwnedItem(String workEmail, Long itemId) {
    Restaurant restaurant = getRestaurantOf(workEmail);

    return menuItemRepository.findByIdAndRestaurant(itemId, restaurant)
            .orElseThrow(() -> new IllegalArgumentException("Menu item not found"));
}


// 4. DELETE ITEM: the vendor removes one item of their own restaurant
@Transactional
public void deleteItem(String workEmail, Long itemId) {
    // Finds the item only inside the vendor's own restaurant
    MenuItem item = getOwnedItem(workEmail, itemId);

    menuItemRepository.delete(item);
}

// Switch items on and off : flips available between true and false
@Transactional
public MenuItemResponse toggleAvailability(String workEmail, Long itemId) {
    // Finds the item only inside the vendor's own restaurant
    MenuItem item = getOwnedItem(workEmail, itemId);

    if (item.isAvailable()) {
        item.setAvailable(false);
    } else {
        item.setAvailable(true);
    }

    MenuItem savedItem = menuItemRepository.save(item);

    return toResponse(savedItem);
}
   
}   