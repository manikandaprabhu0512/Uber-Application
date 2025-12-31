package com.example.Uber_Socket.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverNotificationDTO {

    private String pickUpLocationLatitude;
    private String pickUpLocationLongitude;
    private Integer bookingId;

}
