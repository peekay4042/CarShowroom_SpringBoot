package com.example.carshowroomapi.controller;

import com.example.carshowroomapi.dto.RatingDto;
import com.example.carshowroomapi.model.CarShowroom;
import com.example.carshowroomapi.model.Rating;
import com.example.carshowroomapi.service.CarShowroomContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/carshowroom/rating")
public class RatingController {

    private final CarShowroomContainer container;

    @Autowired
    public RatingController(CarShowroomContainer container) {
        this.container = container;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long id) {
        CarShowroom showroom = container.getShowroom(id);
        if (showroom == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salon o podanym ID nie istnieje");
        }

        return ResponseEntity.ok(showroom.getAverageRating());
    }

    @PostMapping
    public ResponseEntity<RatingDto> addRating(@RequestBody RatingDto ratingDto) {
        CarShowroom showroom = container.getShowroom(ratingDto.getShowroomId());
        if (showroom == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salon o podanym ID nie istnieje");
        }

        try {
            Rating rating = new Rating(
                    ratingDto.getScore(),
                    ratingDto.getDescription(),
                    showroom
            );

            showroom.addRating(rating);

            // Aktualizujemy DTO z wygenerowanym ID
            ratingDto.setId(rating.getId());

            return ResponseEntity.status(HttpStatus.CREATED).body(ratingDto);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}