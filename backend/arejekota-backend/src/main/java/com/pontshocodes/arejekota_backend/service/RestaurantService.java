package com.pontshocodes.arejekota_backend.service;

import com.pontshocodes.arejekota_backend.entity.Restaurant;
import com.pontshocodes.arejekota_backend.entity.Vendor;
import com.pontshocodes.arejekota_backend.entity.VendorStatus;
import com.pontshocodes.arejekota_backend.repository.RestaurantRepository;
import com.pontshocodes.arejekota_backend.repository.VendorRepository;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class RestaurantService {

    // The fixed list of cover images a vendor may choose from
    private static final List<String> ALLOWED_COVERS =
            List.of("default", "burger", "bakery", "grill", "pizza", "chicken");

    private final RestaurantRepository restaurantRepository;
    private final VendorRepository vendorRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, VendorRepository vendorRepository) {
        this.restaurantRepository = restaurantRepository;
        this.vendorRepository = vendorRepository;
    }

    public Restaurant createRestaurant(String workEmail, String name, String description, String address,
                                       String phoneNumber, String imageUrl,
                                       LocalTime openingTime, LocalTime closingTime) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Restaurant name can not be empty.");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Address can not be empty.");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number can not be empty.");
        }
        // No cover chosen: use the default one
        if (imageUrl == null || imageUrl.isBlank()) {
            imageUrl = "default";
        }
        // A cover was chosen: it must be on the allowed list
        if (!ALLOWED_COVERS.contains(imageUrl)) {
            throw new IllegalArgumentException("Please choose a valid cover image.");
        }
        if (openingTime == null || closingTime == null) {
            throw new IllegalArgumentException("Opening and closing times are required.");
        }

        Vendor vendor = vendorRepository.findByWorkEmail(workEmail)
                .orElseThrow(() -> new IllegalArgumentException("Vendor not found"));

        if (vendor.getStatus() != VendorStatus.APPROVED) {
            throw new IllegalArgumentException("Vendor must be approved to create a restaurant.");
        }
        if (!vendor.isActive()) {
            throw new IllegalArgumentException("Vendor account is not active.");
        }
        if (restaurantRepository.existsByVendor(vendor)) {
            throw new IllegalArgumentException("This vendor already has a restaurant.");
        }

        Restaurant restaurant = new Restaurant(name, description, address, phoneNumber,
                imageUrl, openingTime, closingTime, vendor);

        return restaurantRepository.save(restaurant);
    }

    // Vendor closes their own restaurant (hidden from customers until reopened)
public void closeRestaurant(String workEmail) {
    Restaurant restaurant = findRestaurantOf(workEmail);

    if (!restaurant.isActive()) {
        throw new IllegalArgumentException("Restaurant is already closed.");
    }

    restaurant.setActive(false);
    restaurantRepository.save(restaurant);
}

// Vendor reopens their own restaurant
public void reopenRestaurant(String workEmail) {
    Restaurant restaurant = findRestaurantOf(workEmail);

    if (restaurant.isActive()) {
        throw new IllegalArgumentException("Restaurant is already open.");
    }

    restaurant.setActive(true);
    restaurantRepository.save(restaurant);
}

// Helper: work email gives the vendor, the vendor gives the restaurant
private Restaurant findRestaurantOf(String workEmail) {
    Vendor vendor = vendorRepository.findByWorkEmail(workEmail)
            .orElseThrow(() -> new IllegalArgumentException("Vendor not found"));

    return restaurantRepository.findByVendor(vendor)
            .orElseThrow(() -> new IllegalArgumentException("You do not have a restaurant yet"));
}
}


