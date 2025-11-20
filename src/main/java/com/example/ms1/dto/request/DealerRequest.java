package com.example.ms1.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.example.ms1.enums.SubscriptionTypeEnum;

public record DealerRequest(
        @NotBlank(message = "Name is required")
        String name,
        
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,
        
        @NotNull(message = "Subscription type is required")
        SubscriptionTypeEnum subscriptionType
) {
}

