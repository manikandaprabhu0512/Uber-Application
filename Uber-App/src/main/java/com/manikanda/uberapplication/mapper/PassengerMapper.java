package com.manikanda.uberapplication.mapper;

import org.springframework.stereotype.Component;

import com.manikanda.uberapplication.dto.PassengerRequest;
import com.manikanda.uberapplication.dto.PassengerResponse;
import com.manikanda.uberapplication.entity.Passenger;

@Component
public class PassengerMapper {
    public Passenger toEntity(PassengerRequest request) {
        return Passenger.builder()
            .name(request.getName())
            .email(request.getEmail())
            .phoneNumber(request.getPhoneNumber())
            .build();
    }

    public PassengerResponse toResponse(Passenger passenger) {
        return PassengerResponse.builder()
            .name(passenger.getName())
            .email(passenger.getEmail())
            .phoneNumber(passenger.getPhoneNumber())
            .createdAt(passenger.getCreatedAt())
            .updateAt(passenger.getUpdatedAt())
            .build();
    }

    public void updateEntity(Passenger passenger, PassengerRequest request) {
        passenger.setName(request.getName());
        passenger.setEmail(request.getEmail());
        passenger.setPhoneNumber(request.getPhoneNumber());
    }
}
