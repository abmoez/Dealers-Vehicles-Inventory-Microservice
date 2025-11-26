package com.example.ms1.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ms1.dto.request.VehicleRequest;
import com.example.ms1.dto.request.VehicleSearchRequest;
import com.example.ms1.dto.request.VehicleUpdateRequest;
import com.example.ms1.dto.response.VehicleResponse;
import com.example.ms1.entity.Dealer;
import com.example.ms1.entity.Vehicle;
import com.example.ms1.enums.SubscriptionTypeEnum;
import com.example.ms1.enums.VehicleStatusEnum;
import com.example.ms1.exception.ResourceNotFoundException;
import com.example.ms1.mapper.VehicleMapper;
import com.example.ms1.repository.DealerRepository;
import com.example.ms1.repository.VehicleRepository;
import com.example.ms1.repository.specification.VehicleSpecification;
import com.example.ms1.security.CustomUserPrincipal;
import com.example.ms1.security.util.TenantContext;

import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {
    
    private final VehicleRepository vehicleRepository;
    private final DealerRepository dealerRepository;
    private final VehicleMapper vehicleMapper;
    
    public VehicleResponse createVehicle(VehicleRequest request) {
        String tenantId = TenantContext.getTenant();
        
        // Extract dealerId from JWT claims
        CustomUserPrincipal principal = (CustomUserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        UUID dealerId = UUID.fromString(principal.getUserId());
        
        // Verify dealer exists and belongs to the same tenant
        Dealer dealer = dealerRepository.findByIdAndTenantId(dealerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + dealerId));
        
        Vehicle vehicle = vehicleMapper.toEntity(request, tenantId, dealer);
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(savedVehicle);
    }
    
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(UUID id) {
        String tenantId = TenantContext.getTenant();
        
        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        
        return vehicleMapper.toResponse(vehicle);
    }
    
    @Transactional(readOnly = true)
    public Page<VehicleResponse> getAllVehicles(
            VehicleSearchRequest searchRequest,
            Pageable pageable,
            String subscription) {
        String tenantId = TenantContext.getTenant();

        Specification<Vehicle> spec = VehicleSpecification.hasTenantId(tenantId);
        
        if (searchRequest.model() != null && !searchRequest.model().isBlank()) {
            spec = spec.and(VehicleSpecification.hasModel(searchRequest.model()));
        }
        
        if (searchRequest.status() != null && !searchRequest.status().isBlank()) {
            VehicleStatusEnum statusEnum = 
                VehicleStatusEnum.valueOf(searchRequest.status().toUpperCase());
            spec = spec.and(VehicleSpecification.hasStatus(statusEnum));
        }
        
        if (searchRequest.priceMin() != null || searchRequest.priceMax() != null) {
            spec = spec.and(VehicleSpecification.priceBetween(
                searchRequest.priceMin(), searchRequest.priceMax()));
        }
        
        if (subscription != null && !subscription.isBlank() && subscription.equalsIgnoreCase("PREMIUM")) {
            spec = spec.and(VehicleSpecification.hasDealerSubscriptionType(SubscriptionTypeEnum.PREMIUM));
        }
        
        Page<Vehicle> vehicles = vehicleRepository.findAll(spec, pageable);
        return vehicles.map(vehicleMapper::toResponse);
    }
    
    public VehicleResponse updateVehicle(UUID id, VehicleUpdateRequest request) {
        String tenantId = TenantContext.getTenant();

        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        
        // Extract dealerId from JWT claims
        CustomUserPrincipal principal = (CustomUserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        UUID dealerId = UUID.fromString(principal.getUserId());
        
        // Verify dealer exists and belongs to the same tenant
        Dealer dealer = dealerRepository.findByIdAndTenantId(dealerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + dealerId));
        
        vehicleMapper.updateEntity(vehicle, request, dealer);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(updatedVehicle);
    }
    
    public void deleteVehicle(UUID id) {
        String tenantId = TenantContext.getTenant();

        Vehicle vehicle = vehicleRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        
        vehicleRepository.delete(vehicle);
    }
}

