package com.example.ms1.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.example.ms1.entity.Vehicle;
import com.example.ms1.enums.VehicleStatusEnum;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID>, JpaSpecificationExecutor<Vehicle> {
    
    Optional<Vehicle> findByIdAndTenantId(UUID id, String tenantId);
    
    Page<Vehicle> findByTenantId(String tenantId, Pageable pageable);
    
    Page<Vehicle> findByTenantIdAndModelContainingIgnoreCase(
            String tenantId, String model, Pageable pageable);
    
    Page<Vehicle> findByTenantIdAndStatus(
            String tenantId, VehicleStatusEnum status, Pageable pageable);
    
    Page<Vehicle> findByTenantIdAndPriceBetween(
            String tenantId, Integer priceMin, Integer priceMax, Pageable pageable);
}
