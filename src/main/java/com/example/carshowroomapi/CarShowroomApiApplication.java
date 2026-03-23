package com.example.carshowroomapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan("com.example.carshowroomapi.model")
public class CarShowroomApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarShowroomApiApplication.class, args);
    }
}