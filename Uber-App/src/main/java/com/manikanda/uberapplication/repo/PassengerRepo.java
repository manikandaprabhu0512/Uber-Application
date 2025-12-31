package com.manikanda.uberapplication.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manikanda.uberapplication.entity.Passenger;

@Repository
public interface PassengerRepo extends JpaRepository<Passenger, Long> {
    Optional<Passenger> findByEmail(String email);
    Boolean existsByEmail(String email);
}
