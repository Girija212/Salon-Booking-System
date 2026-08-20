package com.girija.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.girija.domain.BookingStatus;
import com.girija.dto.BookingRequest;
import com.girija.dto.SalonDTO;
import com.girija.dto.ServiceDTO;
import com.girija.dto.UserDTO;
import com.girija.model.Booking;
import com.girija.model.SalonReport;
import com.girija.repository.BookingRepository;
import com.girija.service.BookingService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingsServiceImpl implements BookingService{

    private final BookingRepository bookingRepository;
    @Override
    public Booking createBooking(BookingRequest booking, UserDTO user, 
                                  SalonDTO salon, 
                                  Set<ServiceDTO> serviceDTOSet) throws Exception {
      int totalDuration = serviceDTOSet.stream()
                          .mapToInt(ServiceDTO::getDuration)
                          .sum();

       LocalDateTime bookingStartTime = booking.getStartTime();
       LocalDateTime bookingEndTime = bookingStartTime.plusMinutes(totalDuration);    
       
       Boolean isSlotAvailable = isTimeSlotAvailable(salon, bookingStartTime, bookingEndTime);

       int totalPrice = serviceDTOSet.stream()
                              .mapToInt(ServiceDTO::getPrice)
                              .sum();

       Set<Long> idList = serviceDTOSet.stream()
                              .map(ServiceDTO::getId)
                              .collect(Collectors.toSet());                      
      Booking newBooking = new Booking();
       newBooking.setCustomerId(user.getId());
       newBooking.setSalonId(salon.getId());
       newBooking.setServiceIds(idList);
       newBooking.setStatus(BookingStatus.PENDING);
       newBooking.setStartTime(bookingStartTime);
       newBooking.setEndTime(bookingEndTime);
       newBooking.setTotalPrice(totalPrice);
      return bookingRepository.save(newBooking);
    }

    public Boolean isTimeSlotAvailable(SalonDTO salonDto,
                                       LocalDateTime bookingStartTime,
                                       LocalDateTime bookingEndTime) throws Exception{
    List<Booking> existingBookings = getBookingBySalon(salonDto.getId());
    LocalDateTime salonOpenTime = salonDto.getOpenTime().atDate(bookingStartTime.toLocalDate());
    LocalDateTime salonCloseTime = salonDto.getCloseTime().atDate(bookingStartTime.toLocalDate());
    if(bookingStartTime.isBefore(salonOpenTime)
          || bookingEndTime.isAfter(salonCloseTime)){
            throw new Exception("Booking time is must be within salon working hours.");
          }
          for (Booking existingBooking: existingBookings){
            LocalDateTime existingBookingStartTime = existingBooking.getStartTime();
            LocalDateTime existingBookingEndTime = existingBooking.getEndTime();
            if(bookingStartTime.isBefore(existingBookingEndTime) 
                && bookingEndTime.isAfter(existingBookingStartTime)){
              throw  new Exception("Slot not available, please choose diffrent time.");
            }
            if(bookingStartTime.isEqual(existingBookingStartTime) 
                || bookingEndTime.isEqual(existingBookingEndTime)){
                    throw  new Exception("Slot not available, please choose diffrent time.");     
                }
          }
       return true;                                 
    }

    @Override
    public List<Booking> getBookingByCustomer(Long customerId) {
       return bookingRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Booking> getBookingBySalon(Long salonId) {
        return bookingRepository.findBySalonId(salonId);
    }

    @Override
    public Booking getBookingById(Long id) throws Exception {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            throw new Exception("Booking not fonud with id:" + id);
        }
        return booking;
    }

    @Override
    public Booking updateBooking(Long BookingId, BookingStatus status) throws Exception {
        Booking booking = getBookingById(BookingId);
        booking.setStatus(status);
        
        return bookingRepository.save(booking);
    }

    @Override
    public List<Booking> getBookingByDate(LocalDate date, Long salonId) {
        List<Booking> allBookings = getBookingBySalon(salonId);

        if (date == null) {
            return allBookings;
        }

      return allBookings.stream()
                     .filter(booking -> 
                             isSameDate(booking.getStartTime(), date) ||
                             isSameDate(booking.getEndTime(), date)
    )
    .collect(Collectors.toList());
        
    }
     private boolean isSameDate(LocalDateTime startTime, LocalDate date) {
        return startTime.toLocalDate().isEqual(date);
    }

    @Override
    public SalonReport getSalonReport(Long salonId) {
        List<Booking> bookings = getBookingBySalon(salonId);

      int totalEarning = bookings.stream()
                .mapToInt(Booking::getTotalPrice)
                .sum();

        Integer totalBooking = bookings.size();
        
        List<Booking> cancelBookings = bookings.stream()
                .filter(booking-> booking.getStatus().equals(BookingStatus.CANCELLED))
                .collect(Collectors.toList());
        Double totalRefund = cancelBookings.stream()
                .mapToDouble(Booking::getTotalPrice)
                .sum();

        SalonReport report = new SalonReport();
            report.setSalonId(salonId);
            report.setCancelledBookings(cancelBookings.size());
            report.setTotalBookings(totalEarning);
            report.setTotalEarnings(totalEarning); 
            report.setTotalRefund(totalRefund);  
            report.setTotalBookings(totalBooking);
            
            return report;
        }

  
}
