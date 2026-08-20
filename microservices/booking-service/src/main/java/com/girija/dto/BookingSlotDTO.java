package com.girija.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BookingSlotDTO {
 private LocalDateTime startTime;
 private LocalDateTime endTIme;
}
