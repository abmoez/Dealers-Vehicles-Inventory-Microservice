package com.example.ms1.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ms1.enums.SubscriptionTypeEnum;
import com.example.ms1.repository.DealerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final DealerRepository dealerRepository;

    public Map<String, Long> getDealersCountBySubscription() {
        List<Object[]> results = dealerRepository.countBySubscriptionType();
        
        Map<String, Long> countBySubscription = new HashMap<>();
        
        // Initialize with 0 for both subscription types
        countBySubscription.put(SubscriptionTypeEnum.BASIC.name(), 0L);
        countBySubscription.put(SubscriptionTypeEnum.PREMIUM.name(), 0L);
        
        // Populate with actual counts from database
        for (Object[] result : results) {
            SubscriptionTypeEnum subscriptionType = (SubscriptionTypeEnum) result[0];
            Long count = (Long) result[1];
            countBySubscription.put(subscriptionType.name(), count);
        }
        
        return countBySubscription;
    }
}
