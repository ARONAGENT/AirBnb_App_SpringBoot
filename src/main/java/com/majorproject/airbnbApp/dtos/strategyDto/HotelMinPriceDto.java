package com.majorproject.airbnbApp.dtos.strategyDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelMinPriceDto {
    private Long id;
    private Long roomId;
    private LocalDate date;
    private BigDecimal price;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


}
