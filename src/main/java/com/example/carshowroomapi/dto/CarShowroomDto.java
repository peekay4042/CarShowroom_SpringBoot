package com.example.carshowroomapi.dto;

public class CarShowroomDto {
    private Long id;
    private String nazwa;
    private int maxPojemnosc;
    private double fillPercentage;
    private int vehicleCount;
    private double averageRating;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNazwa() {
        return nazwa;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public int getMaxPojemnosc() {
        return maxPojemnosc;
    }

    public void setMaxPojemnosc(int maxPojemnosc) {
        this.maxPojemnosc = maxPojemnosc;
    }

    public double getFillPercentage() {
        return fillPercentage;
    }

    public void setFillPercentage(double fillPercentage) {
        this.fillPercentage = fillPercentage;
    }

    public int getVehicleCount() {
        return vehicleCount;
    }

    public void setVehicleCount(int vehicleCount) {
        this.vehicleCount = vehicleCount;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }
}