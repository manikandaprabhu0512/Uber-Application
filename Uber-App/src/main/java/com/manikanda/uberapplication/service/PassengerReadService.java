package com.manikanda.uberapplication.service;

import java.util.List;
import java.util.Optional;

import com.manikanda.uberapplication.dto.PassengerResponse;

public interface PassengerReadService {
    Optional<PassengerResponse> findById(Long id);
    List<PassengerResponse> findAll();
    Optional<PassengerResponse> findEmail(String email);
}
