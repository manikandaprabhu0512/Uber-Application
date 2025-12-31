package com.manikanda.uberapplication.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manikanda.uberapplication.client.GrpcClient;
import com.manikanda.uberapplication.dto.BookingRequest;
import com.manikanda.uberapplication.dto.BookingResponse;
import com.manikanda.uberapplication.dto.DriverLocationDTO;
import com.manikanda.uberapplication.entity.Booking;
import com.manikanda.uberapplication.entity.Driver;
import com.manikanda.uberapplication.entity.Passenger;
import com.manikanda.uberapplication.entity.Booking.BookingStatus;
import com.manikanda.uberapplication.mapper.BookingMapper;
import com.manikanda.uberapplication.repo.BookingRepo;
import com.manikanda.uberapplication.repo.DriverRepo;
import com.manikanda.uberapplication.repo.PassengerRepo;
import com.manikanda.uberapplication.service.BookingService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepo bookingRepo;
    private final BookingMapper bookingMapper;
    private final PassengerRepo passengerRepo;
    private final DriverRepo driverRepo;
    private final RedisLocationServiceImpl redisLocationServiceImpl;
    private final GrpcClient grpcClient;

    @Override
    @Transactional(readOnly = true)
    public Optional<BookingResponse> findById(Long id) {
        return bookingRepo.findById(id).map(bookingMapper::toResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> findAll() {
        return bookingRepo.findAll().stream()
        .map(bookingMapper::toResponse)
        .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> findByPassengerId(Long passengerId) {
        Passenger passenger = passengerRepo.findById(passengerId).orElseThrow(() -> new IllegalArgumentException("Passenger with Id: " + passengerId + " not found"));
        
        return bookingRepo.findByPassenger(passenger).stream()
        .map(bookingMapper::toResponse)
        .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> findByDriverId(Long driverId) {
        Driver driver = driverRepo.findById(driverId).orElseThrow(() -> new IllegalArgumentException("Driver with Id: " + driverId + " not found"));
        
        return bookingRepo.findByDriver(driver).stream()
        .map(bookingMapper::toResponse)
        .collect(Collectors.toList());
    }
    
    @Override
    public BookingResponse create(BookingRequest request) {
        System.out.println(request);
        Passenger passenger = passengerRepo.findById(request.getPassengerId()).orElseThrow(() -> new IllegalArgumentException("Passenger not found with id: " + request.getPassengerId()));
        
        Driver driver = null;
        Booking.BookingStatus status = Booking.BookingStatus.PENDING;

        if(request.getDriverId() != null) {
            driver = driverRepo.findById(request.getDriverId()).orElseThrow(() -> new IllegalArgumentException("Driver not found with id: " + request.getDriverId()));

            if(!driver.getIsAvailable()) {
                throw new IllegalArgumentException("Driver with id: " + request.getDriverId() + " is not available");
            }
            
            driver.setIsAvailable(false);
            driverRepo.save(driver);
            status = Booking.BookingStatus.CONFIRMED;
        }

        String pickUpLat = request.getPickUpLocationLatitude() != null ? request.getPickUpLocationLatitude().toString() : null;
        String pickUpLng = request.getPickUpLocationLongitude() != null ? request.getPickUpLocationLongitude().toString() : null;

        System.out.println(pickUpLat + " " + pickUpLng);
        
        if(pickUpLat == null || pickUpLng == null) {
            System.out.println("Null Pickup Location");
            throw new IllegalArgumentException("Pickup Location & Latitude are required");
        }

        BigDecimal fare = request.getFare();
        if(fare == null) {
            fare = BigDecimal.ZERO;
        }

        Booking newBooking = Booking.builder()
            .passenger(passenger)
            .driver(driver)
            .pickUpLocationLatitude(pickUpLat)
            .pickUpLocationLongitude(pickUpLng)
            .dropOffLocation(request.getDropOffLocation())
            .status(status)
            .fare(fare)
            .scheduledPickupTime(request.getScheduledPickupTime())
            .build();

        Booking savedBooking = bookingRepo.save(newBooking);

        List<DriverLocationDTO> nearbyDrivers = redisLocationServiceImpl.getNearByDrivers(Double.parseDouble(pickUpLat), Double.parseDouble(pickUpLng), 10.0);

        System.out.println("NearbyDrivers" + nearbyDrivers);

        grpcClient.notifyDriversForNewRide(pickUpLat, pickUpLng, Integer.parseInt(savedBooking.getId().toString()), nearbyDrivers.stream().map(DriverLocationDTO::getDriverId).collect(Collectors.toList()));

        return bookingMapper.toResponse(savedBooking);
    }

    @Override
    public BookingResponse update(Long id, BookingRequest request) {
        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with id: " + id));

        Passenger passenger = booking.getPassenger();
        if (request.getPassengerId() != null && !request.getPassengerId().equals(booking.getPassenger().getId())) {
            passenger = passengerRepo.findById(request.getPassengerId())
                    .orElseThrow(() -> new IllegalArgumentException("Passenger not found with id: " + request.getPassengerId()));
        }
        
        Driver driver = booking.getDriver();
        if (request.getDriverId() != null) {
            if (driver == null || !request.getDriverId().equals(driver.getId())) {
                if (driver != null) {
                    driver.setIsAvailable(true);
                    driverRepo.save(driver);
                }
                
                Driver newDriver = driverRepo.findById(request.getDriverId())
                        .orElseThrow(() -> new IllegalArgumentException("Driver not found with id: " + request.getDriverId()));
                
                if (!newDriver.getIsAvailable()) {
                    throw new IllegalStateException("Driver with id " + request.getDriverId() + " is not available");
                }
                
                newDriver.setIsAvailable(false);
                driverRepo.save(newDriver);
                driver = newDriver;

                if (booking.getStatus() == Booking.BookingStatus.PENDING) {
                    booking.setStatus(Booking.BookingStatus.CONFIRMED);
                }
            }
        }
        
        if (request.getPickUpLocationLatitude() != null) {
            booking.setPickUpLocationLatitude(request.getPickUpLocationLatitude().toString());
        }
        if (request.getPickUpLocationLongitude() != null) {
            booking.setPickUpLocationLongitude(request.getPickUpLocationLongitude().toString());
        }
        
        if (request.getDropOffLocation() != null) {
            booking.setDropOffLocation(request.getDropOffLocation());
        }
        if (request.getFare() != null) {
            booking.setFare(request.getFare());
        }
        if (request.getScheduledPickupTime() != null) {
            booking.setScheduledPickupTime(request.getScheduledPickupTime());
        }
        
        booking.setPassenger(passenger);
        booking.setDriver(driver);
        
        Booking updatedBooking = bookingRepo.save(booking);
        return bookingMapper.toResponse(updatedBooking);
    }

    @Override
    public BookingResponse updateStatus(Long id, BookingStatus status) {
        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with id: " + id));
        
        booking.setStatus(status);
        
        if (status == Booking.BookingStatus.IN_PROGRESS && booking.getActualPickupTime() == null) {
            booking.setActualPickupTime(LocalDateTime.now());
        } else if (status == Booking.BookingStatus.COMPLETED) {
            booking.setCompletedAt(LocalDateTime.now());
            if (booking.getDriver() != null) {
                Driver driver = booking.getDriver();
                driver.setIsAvailable(true);
                driverRepo.save(driver);
            }
        } else if (status == Booking.BookingStatus.CANCELLED) {
            if (booking.getDriver() != null) {
                Driver driver = booking.getDriver();
                driver.setIsAvailable(true);
                driverRepo.save(driver);
            }
        }
        
        Booking updatedBooking = bookingRepo.save(booking);
        return bookingMapper.toResponse(updatedBooking);
    }

    @Override
    public Boolean acceptRide(Long id, Integer driverId) {
        System.out.println("Booking Accepeted");
        Booking booking = bookingRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Booking with Id: " + id + " not found"));

        Driver driver = driverRepo.findById(driverId).orElseThrow(() -> new IllegalArgumentException("Driver with Id: " + driverId + " not found"));

        booking.setDriver(driver);
        driver.setIsAvailable(false);
        driverRepo.save(driver);

        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        bookingRepo.save(booking);

        return true;
    }

    @Override
    public void deleteById(Long id) {
        Booking booking = bookingRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Booking with Id: " + id + " not found"));

        if(booking.getDriver() != null) {
            Driver driver = booking.getDriver();
            driver.setIsAvailable(true);
            driverRepo.save(driver);
        }

        bookingRepo.deleteById(id);;
    }

}
