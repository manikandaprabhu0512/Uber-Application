package com.example.Uber_Socket.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import com.example.Uber_Socket.client.GrpcClient;
import com.example.Uber_Socket.dto.RideAcceptanceDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final GrpcClient grpcClient;

    @MessageMapping("/ride-acceptance")
    public void receiveRideAcceptance(RideAcceptanceDTO rideAcceptanceDTO) {
        try {
            System.out.println("Ride Accepted" + rideAcceptanceDTO.getDriverId());
            boolean success = grpcClient.acceptRide(rideAcceptanceDTO.getDriverId(),rideAcceptanceDTO.getBookingId());

            if(success) {
                log.info("Ride acceptance successful: driverId={}, bookingId={}", rideAcceptanceDTO.getDriverId(), rideAcceptanceDTO.getBookingId());
            } else {
                log.error("Ride acceptance failed: driverId={}, bookingId={}", rideAcceptanceDTO.getDriverId(), rideAcceptanceDTO.getBookingId());
            }

        } catch (Exception e) {
            log.error("Error processing ride acceptance: driverId={}, bookingId={}", rideAcceptanceDTO.getDriverId(), rideAcceptanceDTO.getBookingId(), e);
        }
    }

}
