package com.example.ms1.mapper;

import org.springframework.stereotype.Component;

import com.example.ms1.dto.request.DealerRequest;
import com.example.ms1.dto.request.DealerUpdateRequest;
import com.example.ms1.dto.response.DealerResponse;
import com.example.ms1.entity.Dealer;

@Component
public class DealerMapper {
    
    /**
     * Maps DealerRequest to Dealer entity for creation
     * 
     * @param request the DealerRequest DTO
     * @param tenantId the tenant ID to set on the entity
     * @return a new Dealer entity
     */
    public Dealer toEntity(DealerRequest request, String tenantId) {
        Dealer dealer = new Dealer();
        dealer.setTenantId(tenantId);
        dealer.setName(request.name());
        dealer.setEmail(request.email());
        dealer.setSubscriptionType(request.subscriptionType());
        return dealer;
    }
    
    /**
     * Maps Dealer entity to DealerResponse DTO
     * 
     * @param dealer the Dealer entity
     * @return a DealerResponse DTO
     */
    public DealerResponse toResponse(Dealer dealer) {
        return new DealerResponse(
                dealer.getId(),
                dealer.getName(),
                dealer.getEmail(),
                dealer.getSubscriptionType()
        );
    }
    
    /**
     * Updates a Dealer entity with values from DealerUpdateRequest
     * Only non-null fields from the request are updated
     * 
     * @param dealer the existing Dealer entity to update
     * @param request the DealerUpdateRequest DTO with update values
     */
    public void updateEntity(Dealer dealer, DealerUpdateRequest request) {
        if (request.name() != null && !request.name().isBlank()) {
            dealer.setName(request.name());
        }
        
        if (request.email() != null && !request.email().isBlank()) {
            dealer.setEmail(request.email());
        }
        
        if (request.subscriptionType() != null) {
            dealer.setSubscriptionType(request.subscriptionType());
        }
    }
}

