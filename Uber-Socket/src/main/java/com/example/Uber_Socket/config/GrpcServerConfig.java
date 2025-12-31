package com.example.Uber_Socket.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.example.Uber_Socket.service.RideNotificationServiceImpl;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class GrpcServerConfig {

    @Value("${grpc.server.port:9091}")
    private int grpcServerPort;

    private final RideNotificationServiceImpl rideNotificationServiceImpl;
    
    private Server server;

    @PostConstruct
    public void startGrpcServer() throws IOException {
        server = ServerBuilder
            .forPort(grpcServerPort)
            .addService(rideNotificationServiceImpl)
            .build()
            .start();

        System.out.println("gRPC Server Started on Server: " + grpcServerPort);

        new Thread(
            () -> {
                try {
                    if(server != null) {
                        server.awaitTermination();
                    }
                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                    System.err.println("gRPC Server Interputed");
                }
            }
        ).start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shuting Down gRPC Server...");
            if(server != null) {
                server.shutdown();
            }
        }));
    }

}
