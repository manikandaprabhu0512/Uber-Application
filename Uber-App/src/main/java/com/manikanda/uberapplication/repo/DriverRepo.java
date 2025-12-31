package com.manikanda.uberapplication.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manikanda.uberapplication.entity.Driver;

@Repository
public interface DriverRepo extends JpaRepository<Driver, Long>{
    Optional<Driver> findById(Integer id);
    Optional<Driver> findByEmail(String email);
    Optional<Driver> findByLicenseNumber(String licenseNumber);
    boolean existsByEmail(String email);
    boolean existsByLicenseNumber(String licenseNumber);

}
