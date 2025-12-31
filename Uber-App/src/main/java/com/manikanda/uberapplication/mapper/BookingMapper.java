package com.manikanda.uberapplication.mapper;

import org.springframework.stereotype.Component;

import com.manikanda.uberapplication.dto.BookingRequest;
import com.manikanda.uberapplication.dto.BookingResponse;
import com.manikanda.uberapplication.entity.Booking;
import com.manikanda.uberapplication.entity.Driver;
import com.manikanda.uberapplication.entity.Passenger;

@Component
public class BookingMapper {
    public Booking toEntity(BookingRequest request, Passenger passenger, Driver driver) {
        Booking.BookingStatus status = driver != null ? Booking.BookingStatus.CONFIRMED : Booking.BookingStatus.PENDING;

        return Booking.builder()
            .passenger(passenger)
            .driver(driver)
            .pickUpLocationLatitude(request.getPickUpLocationLatitude().toString())
            .pickUpLocationLongitude(request.getPickUpLocationLongitude().toString())
            .dropOffLocation(request.getDropOffLocation())
            .status(status)
            .scheduledPickupTime(request.getScheduledPickupTime())
            .build();
    }

    public BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
            .id(booking.getId())
            .passengerId(booking.getPassenger() != null ? booking.getPassenger().getId() : null)
            .passengerName(booking.getPassenger() != null ? booking.getPassenger().getName() : null)
            .driverId(booking.getDriver() != null ? booking.getDriver().getId() : null)
            .driverName(booking.getDriver() != null ? booking.getDriver().getName() : null)
            .pickupLocationLatitude(Double.parseDouble(booking.getPickUpLocationLatitude()))
            .pickupLocationLongitude(Double.parseDouble(booking.getPickUpLocationLongitude()))
            .status(booking.getStatus())
            .fare(booking.getFare())
            .createdAt(booking.getCreatedAt())
            .updatedAt(booking.getUpdateAt())
            .scheduledPickupTime(booking.getScheduledPickupTime())
            .actualPickupTime(booking.getActualPickupTime())
            .completedAt(booking.getCompletedAt())
            .build();
    }

    public void updateEntity(Booking booking, BookingRequest request, Passenger passenger, Driver driver) {
        booking.setPassenger(passenger);
        booking.setDriver(driver);
        booking.setPickUpLocationLatitude(request.getPickUpLocationLatitude().toString());
        booking.setPickUpLocationLongitude(request.getPickUpLocationLongitude().toString());
        booking.setDropOffLocation(request.getDropOffLocation());
        booking.setFare(request.getFare());
        booking.setScheduledPickupTime(request.getScheduledPickupTime());
        
        if (driver != null && booking.getStatus() == Booking.BookingStatus.PENDING) {
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
        }
    }
}
