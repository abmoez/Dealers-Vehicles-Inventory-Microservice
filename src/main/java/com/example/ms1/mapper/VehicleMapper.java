package com.example.ms1.mapper;

import org.springframework.stereotype.Component;

import com.example.ms1.dto.request.VehicleRequest;
import com.example.ms1.dto.request.VehicleUpdateRequest;
import com.example.ms1.dto.response.VehicleResponse;
import com.example.ms1.entity.Dealer;
import com.example.ms1.entity.Vehicle;

@Component
public class VehicleMapper {
    
    /**
     * Maps VehicleRequest to Vehicle entity for creation
     * 
     * @param request the VehicleRequest DTO
     * @param tenantId the tenant ID to set on the entity
     * @param dealer the Dealer entity to associate with the vehicle
     * @return a new Vehicle entity
     */
    public Vehicle toEntity(VehicleRequest request, String tenantId, Dealer dealer) {
        Vehicle vehicle = new Vehicle();
        vehicle.setTenantId(tenantId);
        vehicle.setModel(request.model());
        vehicle.setPrice(request.price());
        vehicle.setStatus(request.status());
        vehicle.setDealer(dealer);
        return vehicle;
    }
    
    /**
     * Maps Vehicle entity to VehicleResponse DTO
     * 
     * @param vehicle the Vehicle entity
     * @return a VehicleResponse DTO
     */
    public VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getModel(),
                vehicle.getPrice(),
                vehicle.getStatus(),
                vehicle.getDealer().getId(),
                vehicle.getDealer().getName()
        );
    }
    
    /**
     * Updates a Vehicle entity with values from VehicleUpdateRequest
     * Only non-null fields from the request are updated
     * 
     * @param vehicle the existing Vehicle entity to update
     * @param request the VehicleUpdateRequest DTO with update values
     * @param dealer the Dealer entity to associate with the vehicle (if dealerId is provided in request)
     */
    public void updateEntity(Vehicle vehicle, VehicleUpdateRequest request, Dealer dealer) {
        if (request.model() != null && !request.model().isBlank()) {
            vehicle.setModel(request.model());
        }
        
        if (request.price() != null) {
            vehicle.setPrice(request.price());
        }
        
        if (request.status() != null) {
            vehicle.setStatus(request.status());
        }
        
        if (dealer != null) {
            vehicle.setDealer(dealer);
        }
    }
}

