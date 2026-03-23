package com.example.carshowroomapi.controller;

import com.example.carshowroomapi.dto.VehicleDto;
import com.example.carshowroomapi.model.CarShowroom;
import com.example.carshowroomapi.model.Vehicle;
import com.example.carshowroomapi.service.CarShowroomContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {

    private final CarShowroomContainer container;

    @Autowired
    public VehicleController(CarShowroomContainer container) {
        this.container = container;
    }

    @PostMapping
    public ResponseEntity<VehicleDto> addVehicle(@RequestBody VehicleDto vehicleDto) {
        CarShowroom showroom = container.getShowroom(vehicleDto.getShowroomId());
        if (showroom == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salon o podanym ID nie istnieje");
        }

        Vehicle vehicle = new Vehicle(
                vehicleDto.getMarka(),
                vehicleDto.getModel(),
                vehicleDto.getStan(),
                vehicleDto.getCena(),
                vehicleDto.getPrzebieg(),
                vehicleDto.getRokProdukcji(),
                vehicleDto.getPojemnoscSilnika()
        );

        try {
            showroom.addProduct(vehicle);

            // Aktualizacja DTO z wygenerowanym ID
            vehicleDto.setId(vehicle.getId());

            return ResponseEntity.status(HttpStatus.CREATED).body(vehicleDto);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        // Znajdź pojazd we wszystkich salonach
        for (CarShowroom showroom : container.getAllShowrooms()) {
            for (Vehicle vehicle : showroom.getSamochody()) {
                if (vehicle.getId().equals(id)) {
                    showroom.getProduct(vehicle);
                    return ResponseEntity.noContent().build();
                }
            }
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pojazd o podanym ID nie istnieje");
    }
}