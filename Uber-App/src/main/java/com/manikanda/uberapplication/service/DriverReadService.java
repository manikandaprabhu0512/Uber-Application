package com.manikanda.uberapplication.service;

import java.util.List;
import java.util.Optional;

import com.manikanda.uberapplication.dto.DriverResponse;

public interface DriverReadService {
    Optional<DriverResponse> findById(Long id);
    Optional<DriverResponse> findByEmail(String email);
    Optional<DriverResponse> findByLicenseNumber(String licenseNumber);
    List<DriverResponse> findAll();
    List<DriverResponse> findAvailableDrivers();
}