package com.manikanda.uberapplication.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manikanda.uberapplication.dto.PassengerRequest;
import com.manikanda.uberapplication.dto.PassengerResponse;
import com.manikanda.uberapplication.entity.Passenger;
import com.manikanda.uberapplication.mapper.PassengerMapper;
import com.manikanda.uberapplication.repo.PassengerRepo;
import com.manikanda.uberapplication.service.PassengerService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PassengerServiceImpl implements PassengerService {

    private final PassengerRepo passengerRepo;
    private final PassengerMapper passengerMapper;

    @Override
    public PassengerResponse create(PassengerRequest request) {
        if(passengerRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Passenger with email" + request.getEmail() + " alread exists");
        }

        Passenger passenger = passengerMapper.toEntity(request);
        Passenger savedPassenger = passengerRepo.save(passenger);
        return passengerMapper.toResponse(savedPassenger);
    }

    @Override
    public PassengerResponse update(Long id, PassengerRequest request) {
        Passenger passenger = passengerRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Passenger Not found with id: " + id));

        if(!passenger.getEmail().equals(request.getEmail()) && passengerRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Passenger with email " + request.getEmail() + " is already exists");
        }

        passengerMapper.updateEntity(passenger, request);
        return passengerMapper.toResponse(passengerRepo.save(passenger));
        
    }

    @Override
    public void delete(Long Id) {
        if(!passengerRepo.existsById(Id)) {
            throw new IllegalArgumentException("No Passenger found in this Id: " + Id);
        }

        passengerRepo.deleteById(Id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PassengerResponse> findById(Long id) {
        return passengerRepo.findById(id).map(passengerMapper::toResponse);
    }

    @Override
    public List<PassengerResponse> findAll() {
        return passengerRepo.findAll().stream()
            .map(passengerMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PassengerResponse> findEmail(String email) {
        return passengerRepo.findByEmail(email).map(passengerMapper::toResponse);
    }

}
