package com.example.ms1.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.example.ms1.enums.VehicleStatusEnum;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {
    
    private UUID id;
    private String model;
    private Integer price;
    private VehicleStatusEnum status;
    private UUID dealerId;
    private String dealerName;
}

