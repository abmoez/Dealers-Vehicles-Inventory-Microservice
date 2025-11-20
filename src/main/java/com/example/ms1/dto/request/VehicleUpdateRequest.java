package com.example.ms1.dto.request;

import jakarta.validation.constraints.Min;

import com.example.ms1.enums.VehicleStatusEnum;

import java.util.UUID;

public record VehicleUpdateRequest(
        String model,
        
        @Min(value = 0, message = "Price must be greater than or equal to 0")
        Integer price,
        
        VehicleStatusEnum status,
        
        UUID dealerId
) {
}

