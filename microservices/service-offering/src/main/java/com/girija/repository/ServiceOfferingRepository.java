package com.girija.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.girija.model.ServiceOffering;

import java.util.Set;


public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long>  {

   Set<ServiceOffering> findBySalonId(Long salonId);
}
