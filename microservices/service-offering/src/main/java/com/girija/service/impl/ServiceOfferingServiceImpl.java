package com.girija.service.impl;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import java.util.List;
import org.springframework.stereotype.Service;

import com.girija.dto.CategoryDTO;
import com.girija.dto.SalonDTO;
import com.girija.dto.ServiceDTO;
import com.girija.model.ServiceOffering;
import com.girija.repository.ServiceOfferingRepository;
import com.girija.service.ServiceOfferingService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServiceOfferingServiceImpl implements ServiceOfferingService{

    private final ServiceOfferingRepository serviceOfferingRepository;

    @Override
    public ServiceOffering createService(SalonDTO salonDto, 
                                            ServiceDTO serviceDto, 
                                                  CategoryDTO categoryDto) {
        ServiceOffering serviceOffering = new ServiceOffering();
        serviceOffering.setImage(serviceDto.getImage());
        serviceOffering.setSalonId(salonDto.getId());
        serviceOffering.setName(serviceDto.getName());
        serviceOffering.setDescription(serviceDto.getDescription());
        serviceOffering.setCategoryId(categoryDto.getId()); 
        serviceOffering.setPrice(serviceDto.getPrice());
        serviceOffering.setDuration(serviceDto.getDuration());

        return serviceOfferingRepository.save(serviceOffering);

       
    }

    @Override
    public ServiceOffering updateService(Long serviceId, ServiceOffering service) throws Exception {
        
        ServiceOffering serviceOffering = serviceOfferingRepository.findById(serviceId).orElse(null);
        if (serviceOffering == null) {
            throw new Exception("service not exist with id:"+serviceId);
        }
        
        serviceOffering.setImage(service.getImage());
        serviceOffering.setName(service.getName());
        serviceOffering.setDescription(service.getDescription());
        serviceOffering.setPrice(service.getPrice());
        serviceOffering.setDuration(service.getDuration());

        return serviceOfferingRepository.save(serviceOffering);
    }

    @Override
    public Set<ServiceOffering> getAllServiceBySalonId(Long salonId, Long categoryId) {
        Set<ServiceOffering> services= serviceOfferingRepository
                                      .findBySalonId(salonId);
        if (categoryId != null) {
            services = services.stream().filter((service) -> service.getCategoryId() != null && 
                           service.getCategoryId()== categoryId).collect((Collectors.toSet()));
        }   
        return  services;                         
    }

    @Override
    public Set<ServiceOffering> getServicesbyIds(Set<Long> ids) {
     List<ServiceOffering> services = serviceOfferingRepository.findAllById(ids);
        return new HashSet<>(services);
    }

    @Override
    public ServiceOffering getServiceById(Long id) throws Exception {
        ServiceOffering serviceOffering = serviceOfferingRepository.findById(id).orElse(null);
        if (serviceOffering == null) {
            throw new Exception("service not exist with id:"+id);
        }
        return serviceOffering;
    }
}
