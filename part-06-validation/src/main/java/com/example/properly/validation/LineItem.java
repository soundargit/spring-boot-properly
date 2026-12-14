package com.example.properly.validation;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record LineItem(@NotBlank String sku, @Min(1) int quantity) { }
