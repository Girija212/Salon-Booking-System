package com.girija.dto;

import java.time.LocalDateTime;
import java.util.Set;

import com.girija.domain.BookingStatus;

import lombok.Data;

@Data
public class BookingDTO {

     private Long id;
    
    private Long salonId;

    private Long customerId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Set<Long> serviceIds;

    private BookingStatus status = BookingStatus.PENDING;

}
