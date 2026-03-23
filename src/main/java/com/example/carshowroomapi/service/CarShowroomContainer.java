package com.example.carshowroomapi.service;

import com.example.carshowroomapi.model.CarShowroom;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CarShowroomContainer {
    private final Map<Long, CarShowroom> salony = new HashMap<>();
    private Long nextId = 1L;

    public CarShowroomContainer() {
    }

    public CarShowroom addCenter(String nazwa, int pojemnosc) {
        CarShowroom showroom = new CarShowroom(nazwa, pojemnosc);
        showroom.setId(nextId++);
        salony.put(showroom.getId(), showroom);
        return showroom;
    }

    public void removeCenter(Long id) {
        salony.remove(id);
    }

    public List<String> findEmpty() {
        List<String> emptyCenters = new ArrayList<>();
        for (var entry : salony.entrySet()) {
            if (entry.getValue().getSamochody().isEmpty()) {
                emptyCenters.add(entry.getValue().getNazwa());
            }
        }
        return emptyCenters;
    }

    public void summary() {
        for (var entry : salony.entrySet()) {
            CarShowroom showroom = entry.getValue();
            double fillPercentage = showroom.getFillPercentage();
            System.out.println(showroom.getNazwa() + " - Zapełnienie: " + fillPercentage + "%");
        }
    }

    public CarShowroom getShowroom(Long id) {
        return salony.get(id);
    }

    public Collection<CarShowroom> getAllShowrooms() {
        return salony.values();
    }
}