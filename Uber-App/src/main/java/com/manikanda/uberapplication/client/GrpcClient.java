package com.manikanda.uberapplication.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.manikanda.uberapplication.RideNotificationRequest;
import com.manikanda.uberapplication.RideNotificationResponse;
import com.manikanda.uberapplication.RideNotificationServiceGrpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PostConstruct;

@Component
public class GrpcClient {

    @Value("${grpc.client.port:9091}")
    private int grpcClientPort;

    @Value("${grpc.client.host:localhost}")
    private String grpcClientHost;

    private ManagedChannel channel;

    private RideNotificationServiceGrpc.RideNotificationServiceBlockingStub rideNotificationServiceStub;

    @PostConstruct
    public void init() {
        channel = ManagedChannelBuilder.forAddress(grpcClientHost, grpcClientPort)
            .usePlaintext()
            .build();

        rideNotificationServiceStub = RideNotificationServiceGrpc.newBlockingStub(channel);
    }

    public boolean notifyDriversForNewRide(String pickUpLocationLatitude, String pickUpLocationLongitude, Integer bookingId, List<Integer> driverIds) {
        System.out.println("DriversIds: " + driverIds);
        RideNotificationRequest request = RideNotificationRequest.newBuilder()
        .setPickUpLocationLatitude(pickUpLocationLatitude)
        .setPickUpLocationLongitude(pickUpLocationLongitude)
        .setBookingId(bookingId)
        .addAllDriverIds(driverIds)
        .build();

        RideNotificationResponse response = rideNotificationServiceStub.notifyDriversForNewRide(request);

        return response.getSuccess();
    }

}
