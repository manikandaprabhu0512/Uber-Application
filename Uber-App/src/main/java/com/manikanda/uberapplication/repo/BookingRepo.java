package com.manikanda.uberapplication.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manikanda.uberapplication.entity.Booking;
import com.manikanda.uberapplication.entity.Driver;
import com.manikanda.uberapplication.entity.Passenger;

@Repository
public interface BookingRepo extends JpaRepository<Booking, Long> {
    Optional<Booking> findByIdAndPassenger(Long id, Passenger passenger);
    Optional<Booking> findByIdAndDriver(Long id, Driver driver);
    List<Booking> findByPassenger(Passenger passenger);
    List<Booking> findByDriver(Driver driver);
}
