package com.smartbite.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OrderRequest {

    @NotBlank(message = "Delivery address is required.")
    @Size(max = 255, message = "Address must not exceed 255 characters.")
    private String deliveryAddress;

    private Double deliveryLatitude;
    private Double deliveryLongitude;

    private boolean saveToProfile;

    @NotBlank(message = "Please select a payment method.")
    private String paymentMethod;

    public OrderRequest() {}

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public Double getDeliveryLatitude() { return deliveryLatitude; }
    public void setDeliveryLatitude(Double deliveryLatitude) { this.deliveryLatitude = deliveryLatitude; }

    public Double getDeliveryLongitude() { return deliveryLongitude; }
    public void setDeliveryLongitude(Double deliveryLongitude) { this.deliveryLongitude = deliveryLongitude; }

    public boolean isSaveToProfile() { return saveToProfile; }
    public void setSaveToProfile(boolean saveToProfile) { this.saveToProfile = saveToProfile; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
