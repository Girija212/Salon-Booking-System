package com.girija.service.impl;

import org.springframework.stereotype.Service;
import java.util.List;

import com.girija.model.Salon;
import com.girija.payload.dto.SalonDTO;
import com.girija.payload.dto.UserDTO;
import com.girija.repository.SalonRepository;
import com.girija.service.SalonService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalonServiceImpl implements SalonService {

    
    private final SalonRepository salonRepository;

    @Override
    public Salon createSalon(SalonDTO req, UserDTO user) {
        Salon salon = new Salon();
        salon.setName(req.getName());
        salon.setAddress(req.getAddress());
        salon.setEmail(req.getEmail());
        salon.setCity(req.getCity());
        salon.setImages(req.getImages());
        salon.setOwnerId(user.getId());
        salon.setOpenTime(req.getOpenTime());
        salon.setCloseTime(req.getCloseTime());
        salon.setPhoneNumber(req.getPhoneNumber());

        return salonRepository.save(salon);
    }

    @Override
    public Salon updateSalon(SalonDTO req, UserDTO user, Long salonId) throws Exception {
        Salon existingSalon = salonRepository.findById(salonId)
                .orElseThrow(() -> new Exception("Salon not found with id: " + salonId));

        // ✅ Fix: check ownership properly
        if (!existingSalon.getOwnerId().equals(user.getId())) {
            throw new Exception("You are not authorized to update this salon.");
        }

        // ✅ Update fields
        existingSalon.setCity(req.getCity());
        existingSalon.setName(req.getName());
        existingSalon.setAddress(req.getAddress());
        existingSalon.setEmail(req.getEmail());
        existingSalon.setImages(req.getImages());
        existingSalon.setOpenTime(req.getOpenTime());
        existingSalon.setCloseTime(req.getCloseTime());
        existingSalon.setPhoneNumber(req.getPhoneNumber());

        return salonRepository.save(existingSalon);
    }

    @Override
    public List<Salon> getAllSalons() {
        return salonRepository.findAll();
    }

    @Override
    public Salon getSalonById(Long salonId) throws Exception {
        return salonRepository.findById(salonId)
                .orElseThrow(() -> new Exception("Salon not found with id: " + salonId));
    }

    @Override
    public Salon getSalonByOwnerId(Long ownerId) {
        return salonRepository.findByOwnerId(ownerId);
    }

    @Override
    public List<Salon> searchSalonByCity(String city) {
        return salonRepository.searchSalons(city);
    }
}
