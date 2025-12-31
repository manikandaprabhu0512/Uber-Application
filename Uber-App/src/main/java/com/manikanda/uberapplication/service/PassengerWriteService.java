package com.manikanda.uberapplication.service;

import com.manikanda.uberapplication.dto.PassengerRequest;
import com.manikanda.uberapplication.dto.PassengerResponse;

public interface PassengerWriteService {
    PassengerResponse create(PassengerRequest request);
    PassengerResponse update(Long id, PassengerRequest request);
    void delete(Long Id);
}
