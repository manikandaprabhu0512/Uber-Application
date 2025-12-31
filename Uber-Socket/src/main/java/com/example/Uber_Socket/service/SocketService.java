package com.example.Uber_Socket.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.example.Uber_Socket.dto.DriverNotificationDTO;
import com.example.Uber_Socket.dto.RideRequestDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyDriversForNewRide(RideRequestDTO rideRequestDTO) {
        DriverNotificationDTO driverNotificationDTO = DriverNotificationDTO.builder()
            .pickUpLocationLatitude(rideRequestDTO.getPickUpLocationLatitude())
            .pickUpLocationLongitude(rideRequestDTO.getPickUpLocationLongitude())
            .bookingId(rideRequestDTO.getBookingId())
            .build();

        for (Integer driverId : rideRequestDTO.getDriverIds()) {
            System.out.println("Driver Id:" + driverId);
            log.info("Driver Id: {}", driverId);
            System.out.println("Subscribing to /topic/new-ride/"+driverId);
            messagingTemplate.convertAndSend("/topic/new-ride/"+driverId, driverNotificationDTO);
        }
    }

}
