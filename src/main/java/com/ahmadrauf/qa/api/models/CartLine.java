package com.ahmadrauf.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CartLine(String productId, String name, int unitPrice, int quantity, int lineTotal) {}
