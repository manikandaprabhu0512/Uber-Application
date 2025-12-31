package com.manikanda.uberapplication.service.impl;

import org.springframework.stereotype.Service;

import com.manikanda.uberapplication.RideAcceptanceRequest;
import com.manikanda.uberapplication.RideAcceptanceResponse;
import com.manikanda.uberapplication.RideServiceGrpc;
import com.manikanda.uberapplication.service.BookingService;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RideServiceImpl extends RideServiceGrpc.RideServiceImplBase{

    private final BookingService bookingService;

    @Override
    public void acceptRide(RideAcceptanceRequest request, StreamObserver<RideAcceptanceResponse> responseObserver) {
        System.out.println("Ride Accepted On server Side");
        Boolean success = bookingService.acceptRide(Long.parseLong("" + request.getBookingId()), request.getDriverId());

        RideAcceptanceResponse response = RideAcceptanceResponse.newBuilder()
            .setSuccess(success)
            .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
