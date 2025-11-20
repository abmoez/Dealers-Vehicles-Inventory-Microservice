package com.example.ms1.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.example.ms1.enums.SubscriptionTypeEnum;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DealerResponse {
    
    private UUID id;
    private String name;
    private String email;
    private SubscriptionTypeEnum subscriptionType;
}

