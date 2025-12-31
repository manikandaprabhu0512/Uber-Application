package com.manikanda.uberapplication.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRequest {
    @NotEmpty(message = "Passenger Id is Required")
    private Long passengerId;

    private Long driverId;

    @NotEmpty(message = "Location Latitude is Required")
    private Double pickUpLocationLatitude;

    @NotEmpty(message = "Location Longitude is Required")
    private Double pickUpLocationLongitude;

    @NotEmpty(message = "Drop Off Location is Requried")
    private String dropOffLocation;

    private BigDecimal fare;

    private LocalDateTime scheduledPickupTime;
}
