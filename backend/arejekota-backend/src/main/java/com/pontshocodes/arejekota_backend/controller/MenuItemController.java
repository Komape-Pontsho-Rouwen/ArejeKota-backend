package com.pontshocodes.arejekota_backend.controller;


import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;


import com.pontshocodes.arejekota_backend.dto.MenuItemRequest;
import com.pontshocodes.arejekota_backend.dto.MenuItemResponse;
import com.pontshocodes.arejekota_backend.service.MenuService;

@RestController
@RequestMapping("/api/vendor")
public class MenuItemController {

    private final MenuService menuService;

    public MenuItemController(MenuService menuService){
        this.menuService=menuService;
    }
    // Temporary: the work email comes from a header until security reads it from the JWT
    @PostMapping("/add-item")
    public ResponseEntity<MenuItemResponse> addItem(
            @RequestHeader("X-Work-Email") String workEmail,
            @RequestBody MenuItemRequest request) {

        MenuItemResponse response = menuService.addItem(workEmail, request);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/menu")
    public ResponseEntity<List<MenuItemResponse>> getMyMenu(
        @RequestHeader("X-Work-Email") String workEmail) {

        List<MenuItemResponse> response = menuService.getMyMenu(workEmail);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/menu/{id}")
    public ResponseEntity<MenuItemResponse> updateItem(
        @RequestHeader("X-Work-Email") String workEmail,
        @PathVariable("id") Long itemId,
        @RequestBody MenuItemRequest request) {

    MenuItemResponse response = menuService.updateItem(workEmail, itemId, request);

    return ResponseEntity.ok(response);
    }

    @DeleteMapping("/menu/{id}")
    public ResponseEntity<String> deleteItem(
        @RequestHeader("X-Work-Email") String workEmail,
        @PathVariable("id") Long itemId) {

    menuService.deleteItem(workEmail, itemId);

    String message = "Menu item deleted.";

    return ResponseEntity.ok(message);

    }

    @PutMapping("/menu/{id}/availability")
    public ResponseEntity<MenuItemResponse> toggleAvailability(
        @RequestHeader("X-Work-Email") String workEmail,
        @PathVariable("id") Long itemId) {

    MenuItemResponse response = menuService.toggleAvailability(workEmail, itemId);

    return ResponseEntity.ok(response);
}


  



}

