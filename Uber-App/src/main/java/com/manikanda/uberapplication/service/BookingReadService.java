package com.manikanda.uberapplication.service;

import java.util.List;
import java.util.Optional;

import com.manikanda.uberapplication.dto.BookingResponse;


public interface BookingReadService {
    Optional<BookingResponse> findById(Long id);
    List<BookingResponse> findAll();
    List<BookingResponse> findByPassengerId(Long passengerId);
    List<BookingResponse> findByDriverId(Long driverId);
}
