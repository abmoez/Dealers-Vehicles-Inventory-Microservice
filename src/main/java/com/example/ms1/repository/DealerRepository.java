package com.example.ms1.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.ms1.entity.Dealer;

@Repository
public interface DealerRepository extends JpaRepository<Dealer, UUID> {
    
    Optional<Dealer> findByIdAndTenantId(UUID id, String tenantId);
    
    Page<Dealer> findByTenantId(String tenantId, Pageable pageable);
    
    boolean existsByEmailAndTenantId(String email, String tenantId);
    
    boolean existsByEmailAndTenantIdAndIdNot(String email, String tenantId, UUID id);
    
    @Query("SELECT d.subscriptionType, COUNT(d) FROM Dealer d GROUP BY d.subscriptionType")
    List<Object[]> countBySubscriptionType();
}
