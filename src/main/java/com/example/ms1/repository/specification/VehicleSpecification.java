package com.example.ms1.repository.specification;

import org.springframework.data.jpa.domain.Specification;

import com.example.ms1.entity.Vehicle;
import com.example.ms1.enums.SubscriptionTypeEnum;
import com.example.ms1.enums.VehicleStatusEnum;

public class VehicleSpecification {
    
    public static Specification<Vehicle> hasTenantId(String tenantId) {
        return (root, query, cb) -> cb.equal(root.get("tenantId"), tenantId);
    }
    
    public static Specification<Vehicle> hasModel(String model) {
        return (root, query, cb) -> 
            cb.like(cb.lower(root.get("model")), "%" + model.toLowerCase() + "%");
    }
    
    public static Specification<Vehicle> hasStatus(VehicleStatusEnum status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
    
    public static Specification<Vehicle> priceBetween(Integer priceMin, Integer priceMax) {
        return (root, query, cb) -> {
            if (priceMin != null && priceMax != null) {
                return cb.between(root.get("price"), priceMin, priceMax);
            } else if (priceMin != null) {
                return cb.greaterThanOrEqualTo(root.get("price"), priceMin);
            } else if (priceMax != null) {
                return cb.lessThanOrEqualTo(root.get("price"), priceMax);
            }
            return cb.conjunction();
        };
    }

    public static Specification<Vehicle> hasDealerSubscriptionType(SubscriptionTypeEnum subscriptionType) {
        return (root, query, cb) -> cb.equal(root.get("dealer").get("subscriptionType"), subscriptionType);
    }
}

