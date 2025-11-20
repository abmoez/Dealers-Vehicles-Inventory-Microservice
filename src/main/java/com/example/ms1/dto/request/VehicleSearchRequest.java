package com.example.ms1.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record VehicleSearchRequest(
        @Pattern(regexp = "^[A-Za-z0-9\\s]+$", message = "Model must contain only letters, numbers, and spaces")
        String model,
        
        @Pattern(regexp = "^(AVAILABLE|SOLD)$", flags = Pattern.Flag.CASE_INSENSITIVE, 
                 message = "Status must be either AVAILABLE or SOLD")
        String status,
        
        @Min(value = 0, message = "Minimum price must be greater than or equal to 0")
        Integer priceMin,
        
        @Min(value = 0, message = "Maximum price must be greater than or equal to 0")
        Integer priceMax
) {
}

