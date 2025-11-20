package com.example.ms1.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.example.ms1.enums.VehicleStatusEnum;

import java.util.UUID;

public record VehicleRequest(
        @NotBlank(message = "Model is required")
        String model,
        
        @NotNull(message = "Price is required")
        @Min(value = 0, message = "Price must be greater than or equal to 0")
        Integer price,
        
        @NotNull(message = "Status is required")
        VehicleStatusEnum status,
        
        @NotNull(message = "Dealer ID is required")
        UUID dealerId
) {
}

