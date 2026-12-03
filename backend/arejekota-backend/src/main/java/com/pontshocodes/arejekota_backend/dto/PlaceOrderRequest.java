package com.pontshocodes.arejekota_backend.dto;

import com.pontshocodes.arejekota_backend.entity.PaymentMethod;

import java.util.List;

public class PlaceOrderRequest {

    private Long restaurantId;
    private PaymentMethod paymentMethod;
    private String note;
    private List<OrderItemRequest> items;

    public PlaceOrderRequest() {}

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public List<OrderItemRequest> getItems() { return items; }
    public void setItems(List<OrderItemRequest> items) { this.items = items; }
}