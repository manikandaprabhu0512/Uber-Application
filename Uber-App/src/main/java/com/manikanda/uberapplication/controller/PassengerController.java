package com.manikanda.uberapplication.controller;

import com.manikanda.uberapplication.dto.PassengerRequest;
import com.manikanda.uberapplication.dto.PassengerResponse;
import com.manikanda.uberapplication.service.PassengerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/passengers")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerService passengerService;

    @PostMapping
    public ResponseEntity<PassengerResponse> createPassenger(@Valid @RequestBody PassengerRequest request) {
        try{
          PassengerResponse passenger = passengerService.create(request);
          return ResponseEntity.status(HttpStatus.CREATED).body(passenger);
        } catch(IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<PassengerResponse> getPassengerByEmail(@PathVariable String email) {
        return passengerService.findEmail(email).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PassengerResponse> getPassengerById(@PathVariable Long id) {
        return passengerService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<PassengerResponse>> getAllPassenger() {
        List<PassengerResponse> passengers = passengerService.findAll();
        return ResponseEntity.ok(passengers);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePassenger(@PathVariable Long id) {
        try {
            passengerService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.noContent().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<PassengerResponse> updatePassengerDetails(@PathVariable Long id, @Valid @RequestBody PassengerRequest request) {
        try {
            PassengerResponse passengerResponse = passengerService.update(id, request);
            return ResponseEntity.ok(passengerResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

}
