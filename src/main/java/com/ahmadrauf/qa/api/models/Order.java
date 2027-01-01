package com.ahmadrauf.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Order(
    String id,
    String status,
    List<CartLine> items,
    int subtotal,
    int shippingCost,
    int tax,
    int total,
    Shipping shipping,
    String createdAt) {}
