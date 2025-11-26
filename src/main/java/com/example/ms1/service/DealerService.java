package com.example.ms1.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ms1.dto.request.DealerRequest;
import com.example.ms1.dto.request.DealerUpdateRequest;
import com.example.ms1.dto.response.DealerResponse;
import com.example.ms1.entity.Dealer;
import com.example.ms1.exception.BadRequestException;
import com.example.ms1.exception.ResourceNotFoundException;
import com.example.ms1.mapper.DealerMapper;
import com.example.ms1.repository.DealerRepository;
import com.example.ms1.security.util.TenantContext;

import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DealerService {
    
    private final DealerRepository dealerRepository;
    private final DealerMapper dealerMapper;
    
    public DealerResponse createDealer(DealerRequest request) {
        String tenantId = TenantContext.getTenant();

        
        // Check if email already exists for this tenant
        if (dealerRepository.existsByEmailAndTenantId(request.email(), tenantId)) {
            throw new BadRequestException("Dealer with email " + request.email() + " already exists");
        }
        
        Dealer dealer = dealerMapper.toEntity(request, tenantId);
        Dealer savedDealer = dealerRepository.save(dealer);
        return dealerMapper.toResponse(savedDealer);
    }
    
    @Transactional(readOnly = true)
    public DealerResponse getDealerById(UUID id) {
        String tenantId = TenantContext.getTenant();

        
        Dealer dealer = dealerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + id));
        
        return dealerMapper.toResponse(dealer);
    }
    
    @Transactional(readOnly = true)
    public Page<DealerResponse> getAllDealers(Pageable pageable) {
        String tenantId = TenantContext.getTenant();

        
        Page<Dealer> dealers = dealerRepository.findByTenantId(tenantId, pageable);
        return dealers.map(dealerMapper::toResponse);
    }
    
    public DealerResponse updateDealer(UUID id, DealerUpdateRequest request) {
        String tenantId = TenantContext.getTenant();

        
        Dealer dealer = dealerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + id));
        
        // Check if email already exists for another dealer in the same tenant
        if (request.email() != null && !request.email().isBlank()) {
            if (dealerRepository.existsByEmailAndTenantIdAndIdNot(request.email(), tenantId, id)) {
                throw new BadRequestException("Dealer with email " + request.email() + " already exists");
            }
        }
        
        dealerMapper.updateEntity(dealer, request);
        Dealer updatedDealer = dealerRepository.save(dealer);
        return dealerMapper.toResponse(updatedDealer);
    }
    
    public void deleteDealer(UUID id) {
        String tenantId = TenantContext.getTenant();

        
        Dealer dealer = dealerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + id));
        
        dealerRepository.delete(dealer);
    }
}

