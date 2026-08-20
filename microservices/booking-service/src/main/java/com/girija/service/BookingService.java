package com.girija.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.girija.domain.BookingStatus;
import com.girija.dto.BookingRequest;
import com.girija.dto.SalonDTO;
import com.girija.dto.ServiceDTO;
import com.girija.dto.UserDTO;
import com.girija.model.Booking;
import com.girija.model.SalonReport;

public interface  BookingService {

    Booking createBooking(BookingRequest booking, UserDTO user, SalonDTO salon,
                            Set<ServiceDTO> serviceDTOSet) throws Exception;

    List<Booking> getBookingByCustomer(Long customerId);
    List<Booking> getBookingBySalon(Long salonId);
    Booking getBookingById(Long id) throws Exception;
    Booking updateBooking(Long BookingId, BookingStatus status) throws Exception;
    List<Booking> getBookingByDate(LocalDate date, Long salonId);
    SalonReport getSalonReport(Long salonId);
    
}
