package com.example.ms1.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ms1.service.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("dealers/countBySubscription")
    public ResponseEntity<Map<String, Long>> getDealersCountBySubscription() {
        Map<String, Long> countBySubscription = adminService.getDealersCountBySubscription();
        return ResponseEntity.ok(countBySubscription);
    }
}
