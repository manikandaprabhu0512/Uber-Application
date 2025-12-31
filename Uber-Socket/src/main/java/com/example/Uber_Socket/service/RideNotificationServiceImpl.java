package com.example.Uber_Socket.service;

import org.springframework.stereotype.Service;

import com.manikanda.uberapplication.RideNotificationRequest;
import com.manikanda.uberapplication.RideNotificationResponse;
import com.manikanda.uberapplication.RideNotificationServiceGrpc;
import com.example.Uber_Socket.dto.RideRequestDTO;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideNotificationServiceImpl extends RideNotificationServiceGrpc.RideNotificationServiceImplBase{

    private final SocketService socketService;

    @Override
    public void notifyDriversForNewRide(RideNotificationRequest request, StreamObserver<RideNotificationResponse> response) {
        log.info("notify function called");
        RideRequestDTO rideRequestDTO = RideRequestDTO.builder()
            .pickUpLocationLatitude(request.getPickUpLocationLatitude())
            .pickUpLocationLongitude(request.getPickUpLocationLongitude())
            .bookingId(request.getBookingId())
            .driverIds(request.getDriverIdsList())
            .build();

            System.out.println("Ride Request DTO "+rideRequestDTO);
        socketService.notifyDriversForNewRide(rideRequestDTO);
        response.onNext(RideNotificationResponse.newBuilder().setSuccess(true).build());
        response.onCompleted();
    }

}
