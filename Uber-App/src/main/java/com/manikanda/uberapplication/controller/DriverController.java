package com.manikanda.uberapplication.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.manikanda.uberapplication.dto.DriverRequest;
import com.manikanda.uberapplication.dto.DriverResponse;
import com.manikanda.uberapplication.service.DriverService;
import com.manikanda.uberapplication.service.impl.DriverServiceImpl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;





@RestController
@RequestMapping("/api/driver")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;
    private final DriverServiceImpl driverServiceImpl;

    @PostMapping
    public ResponseEntity<DriverResponse> createDriver(@Valid @RequestBody DriverRequest request) {
        try {
            DriverResponse driverResponse = driverService.create(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(driverResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriverResponse> findDriverById(@PathVariable Long id) {
        //Verbose Code
            //if (driverService.findById(id).isPresent()) {
            //     return ResponseEntity.ok(driverService.findById(id).get());
            // } else {
            //     return ResponseEntity.notFound().build();
            // }
            // ResponseEntity::ok is shorthand for:
            // java
            // .map(driver -> ResponseEntity.ok(driver))
        return driverService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<DriverResponse> findDriverbyEmail(@PathVariable String email) {
        return driverService.findByEmail(email).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/license-number/{licenseNumber}")
    public ResponseEntity<DriverResponse> findDriverbyLicenseNumber(@PathVariable String licenseNumber) {
        return driverService.findByLicenseNumber(licenseNumber).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<DriverResponse>> findAllDriver() {
        List<DriverResponse> drivers = driverService.findAll();
        return ResponseEntity.ok(drivers);
    }
    
    @GetMapping("/available")
    public ResponseEntity<List<DriverResponse>> findAllAvailableDriver() {
        List<DriverResponse> availableDrivers = driverService.findAvailableDrivers();
        return ResponseEntity.ok(availableDrivers); 
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<DriverResponse> updateDriverDetails(@PathVariable Long id,@Valid @RequestBody DriverRequest request) {
        try {
            DriverResponse driver = driverService.update(id, request);
            return ResponseEntity.ok(driver);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable Long id) {
        try {
            driverService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.noContent().build();
        }
    }
    
    @PutMapping("/toggle/{id}")
    public ResponseEntity<Void> toggleAvailable(@PathVariable Long id) {
        try {
            driverServiceImpl.toggleAvailable(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.noContent().build();
        }
    }
    

}
