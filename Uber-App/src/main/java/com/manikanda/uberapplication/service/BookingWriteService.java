package com.manikanda.uberapplication.service;

import com.manikanda.uberapplication.dto.BookingRequest;
import com.manikanda.uberapplication.dto.BookingResponse;
import com.manikanda.uberapplication.entity.Booking;

public interface BookingWriteService {
    BookingResponse create(BookingRequest request);
    BookingResponse update(Long id, BookingRequest request);
    BookingResponse updateStatus(Long id, Booking.BookingStatus status);
    Boolean acceptRide(Long id, Integer driverId);
    void deleteById(Long id);
}
