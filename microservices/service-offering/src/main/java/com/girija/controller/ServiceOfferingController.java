package com.girija.controller;

import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.girija.model.ServiceOffering;
import com.girija.service.ServiceOfferingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/service-offering")
@RequiredArgsConstructor
public class ServiceOfferingController {

    private final  ServiceOfferingService serviceOfferingService;

    @GetMapping("/salon/{salonId}")
    public ResponseEntity<Set<ServiceOffering>> getServiceBySalonId(
           @PathVariable Long salonId,
           @RequestParam(required = false) Long categoryId 
    ){
        Set<ServiceOffering> serviceOfferings = serviceOfferingService
                      .getAllServiceBySalonId(salonId, categoryId);
        return ResponseEntity.ok(serviceOfferings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceOffering> getServiceById(
           @PathVariable Long id
    )throws Exception{
        ServiceOffering serviceOffering = serviceOfferingService
                      .getServiceById(id);
        return ResponseEntity.ok(serviceOffering);
    }

    @GetMapping("/list/{id}")
    public ResponseEntity<Set<ServiceOffering>> getServiceByIds(
           @PathVariable Set<Long> ids
    ){
        Set<ServiceOffering> serviceOfferings = serviceOfferingService
                      .getServicesbyIds(ids);
        return ResponseEntity.ok(serviceOfferings);
    }

}
