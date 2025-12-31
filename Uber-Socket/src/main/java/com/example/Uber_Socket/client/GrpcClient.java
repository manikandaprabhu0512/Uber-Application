package com.example.Uber_Socket.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.manikanda.uberapplication.RideAcceptanceRequest;
import com.manikanda.uberapplication.RideAcceptanceResponse;
import com.manikanda.uberapplication.RideServiceGrpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PostConstruct;

@Component
public class GrpcClient {
    @Value("${grpc.client.port:9090}")
    private int grpcClientPort;

    @Value("${grpc.client.host:localhost}")
    private String grpcClientHost;

    private ManagedChannel channel;

    private RideServiceGrpc.RideServiceBlockingStub rideServiceBlockingStub;

    @PostConstruct
    public void init() {
        channel = ManagedChannelBuilder.forAddress(grpcClientHost, grpcClientPort)
            .usePlaintext()
            .build();

        rideServiceBlockingStub = RideServiceGrpc.newBlockingStub(channel);
    }

    public boolean acceptRide(Integer driverId, Integer bookingId) {
        System.out.println("gRPC Client Accept Ride Called");
        RideAcceptanceRequest request = RideAcceptanceRequest.newBuilder().setDriverId(driverId).setBookingId(bookingId).build();

        RideAcceptanceResponse response = rideServiceBlockingStub.acceptRide(request);

        System.out.println("Accept Ride request sent");

        return response.getSuccess();
    }
}
