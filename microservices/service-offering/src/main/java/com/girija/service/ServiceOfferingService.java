package com.girija.service;

import java.util.Set;

import com.girija.dto.CategoryDTO;
import com.girija.dto.SalonDTO;
import com.girija.dto.ServiceDTO;
import com.girija.model.ServiceOffering;


public interface  ServiceOfferingService {
        ServiceOffering createService(SalonDTO salonDto,
                                        ServiceDTO serviceDto,
                                        CategoryDTO categoryDto);
       ServiceOffering updateService(Long salonId,ServiceOffering service) throws Exception;
       
      Set<ServiceOffering> getAllServiceBySalonId(Long salonId,Long categoryId);

      Set<ServiceOffering> getServicesbyIds(Set<Long> ids);

      ServiceOffering getServiceById(Long id) throws Exception;
}
