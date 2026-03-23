package com.example.carshowroomapi.controller;

import com.example.carshowroomapi.dto.CarShowroomDto;
import com.example.carshowroomapi.dto.VehicleDto;
import com.example.carshowroomapi.model.CarShowroom;
import com.example.carshowroomapi.model.Vehicle;
import com.example.carshowroomapi.service.CarShowroomContainer;
import com.opencsv.CSVWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class CarShowroomController {

    private final CarShowroomContainer container;

    @Autowired
    public CarShowroomController(CarShowroomContainer container) {
        this.container = container;
    }

    @GetMapping("/carshowrooms")
    public ResponseEntity<List<CarShowroomDto>> getAllShowrooms() {
        List<CarShowroomDto> showroomDtos = container.getAllShowrooms().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(showroomDtos);
    }

    @GetMapping("/carshowroom/{id}")
    public ResponseEntity<List<VehicleDto>> getVehiclesInShowroom(@PathVariable Long id) {
        CarShowroom showroom = container.getShowroom(id);
        if (showroom == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salon o podanym ID nie istnieje");
        }

        List<VehicleDto> vehicleDtos = showroom.getSamochody().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(vehicleDtos);
    }

    @GetMapping("/carshowroom/{id}/csv")
    public ResponseEntity<String> getVehiclesAsCsv(@PathVariable Long id) {
        CarShowroom showroom = container.getShowroom(id);
        if (showroom == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salon o podanym ID nie istnieje");
        }

        StringWriter stringWriter = new StringWriter();
        try (CSVWriter csvWriter = new CSVWriter(stringWriter)) {
            // Nagłówki
            String[] header = {"ID", "Marka", "Model", "Stan", "Cena", "Przebieg", "Rok produkcji", "Pojemność silnika"};
            csvWriter.writeNext(header);

            // Dane
            for (Vehicle vehicle : showroom.getSamochody()) {
                String[] data = {
                        vehicle.getId().toString(),
                        vehicle.getMarka(),
                        vehicle.getModel(),
                        vehicle.getStan().toString(),
                        String.valueOf(vehicle.getCena()),
                        String.valueOf(vehicle.getPrzebieg()),
                        String.valueOf(vehicle.getRokProdukcji()),
                        String.valueOf(vehicle.getPojemnoscSilnika())
                };
                csvWriter.writeNext(data);
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Błąd podczas generowania pliku CSV");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=vehicles.csv");

        return new ResponseEntity<>(stringWriter.toString(), headers, HttpStatus.OK);
    }

    @PostMapping("/carshowroom")
    public ResponseEntity<CarShowroomDto> addCarShowroom(@RequestBody CarShowroomDto showroomDto) {
        CarShowroom showroom = container.addCenter(showroomDto.getNazwa(), showroomDto.getMaxPojemnosc());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDto(showroom));
    }

    @DeleteMapping("/carshowroom/{id}")
    public ResponseEntity<Void> deleteCarShowroom(@PathVariable Long id) {
        CarShowroom showroom = container.getShowroom(id);
        if (showroom == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salon o podanym ID nie istnieje");
        }

        container.removeCenter(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/carshowrooms/{id}/fill")
    public ResponseEntity<Double> getShowroomFill(@PathVariable Long id) {
        CarShowroom showroom = container.getShowroom(id);
        if (showroom == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salon o podanym ID nie istnieje");
        }

        return ResponseEntity.ok(showroom.getFillPercentage());
    }

    // Metody pomocnicze do mapowania Entity -> DTO
    private CarShowroomDto mapToDto(CarShowroom showroom) {
        CarShowroomDto dto = new CarShowroomDto();
        dto.setId(showroom.getId());
        dto.setNazwa(showroom.getNazwa());
        dto.setMaxPojemnosc(showroom.getMaxPojemnosc());
        dto.setFillPercentage(showroom.getFillPercentage());
        dto.setVehicleCount(showroom.getSamochody().size());
        dto.setAverageRating(showroom.getAverageRating());
        return dto;
    }

    private VehicleDto mapToDto(Vehicle vehicle) {
        VehicleDto dto = new VehicleDto();
        dto.setId(vehicle.getId());
        dto.setMarka(vehicle.getMarka());
        dto.setModel(vehicle.getModel());
        dto.setStan(vehicle.getStan());
        dto.setCena(vehicle.getCena());
        dto.setPrzebieg(vehicle.getPrzebieg());
        dto.setRokProdukcji(vehicle.getRokProdukcji());
        dto.setPojemnoscSilnika(vehicle.getPojemnoscSilnika());
        if (vehicle.getShowroom() != null) {
            dto.setShowroomId(vehicle.getShowroom().getId());
        }
        return dto;
    }
}