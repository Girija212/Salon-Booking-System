package com.girija.controller;

import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.girija.dto.CategoryDTO;
import com.girija.dto.SalonDTO;
import com.girija.dto.ServiceDTO;
import com.girija.model.ServiceOffering;
import com.girija.service.ServiceOfferingService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/service-offering/salon-owner")
@RestController
public class SalonServiceOfferingController {
    
     private final  ServiceOfferingService serviceOfferingService;

    @PostMapping
    public ResponseEntity<ServiceOffering> createService(
           @RequestBody ServiceDTO serviceDTO
          
    ){
        SalonDTO salonDTO = new SalonDTO();
        salonDTO.setId(1L);
         
         CategoryDTO categoryDTO = new CategoryDTO();
         categoryDTO.setId(serviceDTO.getCategory());   

            ServiceOffering serviceOfferings = serviceOfferingService
                      .createService(salonDTO, serviceDTO, categoryDTO);
        return ResponseEntity.ok(serviceOfferings);
    }

    
    @PostMapping("/{id}")
    public ResponseEntity<ServiceOffering> updateService(
        @PathVariable Long id,
           @RequestBody ServiceOffering serviceOffering
          
    ) throws Exception{  

            ServiceOffering serviceOfferings = serviceOfferingService
                      .updateService(id, serviceOffering);
        return ResponseEntity.ok(serviceOfferings);
    }

}
