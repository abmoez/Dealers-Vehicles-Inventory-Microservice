package com.example.ms1.dto.request;

import jakarta.validation.constraints.Email;

import com.example.ms1.enums.SubscriptionTypeEnum;

public record DealerUpdateRequest(
        String name,
        
        @Email(message = "Email must be valid")
        String email,
        
        SubscriptionTypeEnum subscriptionType
) {
}

