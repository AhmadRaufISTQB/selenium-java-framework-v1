package com.ahmadrauf.qa.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Product(String id, String name, String category, int price, int stock) {}
