package com.manikanda.uberapplication.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manikanda.uberapplication.dto.DriverRequest;
import com.manikanda.uberapplication.dto.DriverResponse;
import com.manikanda.uberapplication.entity.Driver;
import com.manikanda.uberapplication.mapper.DriverMapper;
import com.manikanda.uberapplication.repo.DriverRepo;
import com.manikanda.uberapplication.service.DriverService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class DriverServiceImpl implements DriverService{

    private final DriverRepo driverRepo;
    private final DriverMapper driverMapper;

    
    @Override
    @Transactional(readOnly = true)
    public Optional<DriverResponse> findById(Long id) {
        //Transforms: Optional<Driver> → Optional<DriverResponse>
        return driverRepo.findById(id).map(driverMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DriverResponse> findByEmail(String email) {
        return driverRepo.findByEmail(email).map(driverMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DriverResponse> findByLicenseNumber(String licenseNumber) {
        return driverRepo.findByLicenseNumber(licenseNumber).map(driverMapper::toResponse);
    }

    @Override
    public List<DriverResponse> findAll() {
        return driverRepo.findAll().stream()
            .map(driverMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    public List<DriverResponse> findAvailableDrivers() {
        return driverRepo.findAll().stream()
            .filter(Driver::getIsAvailable) //Refer Course again.
            .map(driverMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    public DriverResponse create(DriverRequest request) {
        if(driverRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Driver with Email: " + request.getEmail() + " already Exists");
        }
        
        Driver driver = driverMapper.toEntity(request);
        Driver savedDriver = driverRepo.save(driver);
        return driverMapper.toResponse(savedDriver);
    }

    @Override
    public DriverResponse update(Long id, DriverRequest request) {
        System.out.println("Update Service fired");
        Driver driver = driverRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Driver Not Found with id: " + id));
        
        if(!driver.getEmail().equals(request.getEmail()) && driverRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Driver with Email " + request.getEmail() + " is already exists");
        }
        
        driverMapper.updateEntity(driver, request);
        return driverMapper.toResponse(driverRepo.save(driver));
    }

    @Override
    public void delete(Long id) {
        if(!driverRepo.existsById(id)) {
            throw new IllegalArgumentException("No Driver Found in this id: " + id);
        }

        driverRepo.deleteById(id);

    }


    public void toggleAvailable(Long id) {
        Driver driver = driverRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Driver Not Found"));

        driver.setIsAvailable(!driver.getIsAvailable());
        driverRepo.save(driver);
    }
}
