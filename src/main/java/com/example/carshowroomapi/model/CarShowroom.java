package com.example.carshowroomapi.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "showrooms")
public class CarShowroom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nazwa;
    private int maxPojemnosc;

    @OneToMany(mappedBy = "showroom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Vehicle> samochody = new ArrayList<>();

    @OneToMany(mappedBy = "showroom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Rating> ratings = new ArrayList<>();

    public CarShowroom() {
    }

    public CarShowroom(String nazwa, int maxPojemnosc) {
        this.nazwa = nazwa;
        this.maxPojemnosc = maxPojemnosc;
    }

    public void addProduct(Vehicle v) {
        if (samochody.size() >= maxPojemnosc) {
            throw new IllegalStateException("Nie można dodać pojazdu, salon jest pełny.");
        }
        if (samochody.contains(v)) {
            throw new IllegalStateException("Pojazd znajduje się już w salonie.");
        }
        samochody.add(v);
        v.setShowroom(this);
    }

    public void getProduct(Vehicle v) {
        samochody.remove(v);
        v.setShowroom(null);
    }

    public void removeProduct(String markaLubModel) {
        samochody.removeIf(v -> {
            boolean match = v.getMarka().equalsIgnoreCase(markaLubModel) || v.getModel().equalsIgnoreCase(markaLubModel);
            if (match) {
                v.setShowroom(null);
            }
            return match;
        });
    }

    public List<Vehicle> search(String fragment) {
        return samochody.stream()
                .filter(v -> v.getMarka().equalsIgnoreCase(fragment))
                .sorted(Comparator.comparing(Vehicle::getMarka))
                .toList();
    }

    public List<Vehicle> searchPartial(String fragment) {
        return samochody.stream()
                .filter(v -> v.getMarka().contains(fragment) || v.getModel().contains(fragment))
                .toList();
    }

    public long countByCondition(ItemCondition condition) {
        return samochody.stream()
                .filter(v -> v.getStan() == condition)
                .count();
    }

    public void summary() {
        System.out.println(nazwa + ":");
        samochody.forEach(Vehicle::print);
        System.out.println("Łączna liczba pojazdów: " + samochody.size());
    }

    public List<Vehicle> sortByName() {
        return samochody.stream()
                .sorted(Comparator.comparing(Vehicle::getMarka))
                .toList();
    }

    public List<Vehicle> sortByYear() {
        return samochody.stream()
                .sorted(Comparator.comparingInt(v -> -v.getRokProdukcji()))
                .toList();
    }

    public Vehicle max() {
        return samochody.isEmpty() ? null : Collections.max(samochody, Comparator.comparingDouble(Vehicle::getCena));
    }

    public double averagePrice() {
        return samochody.stream()
                .mapToDouble(Vehicle::getCena)
                .average()
                .orElse(0);
    }

    public double getFillPercentage() {
        if (maxPojemnosc == 0) return 0;
        return (samochody.size() / (double) maxPojemnosc) * 100;
    }

    public double getAverageRating() {
        if (ratings.isEmpty()) return 0;
        return ratings.stream()
                .mapToInt(Rating::getScore)
                .average()
                .orElse(0);
    }

    public void addRating(Rating rating) {
        ratings.add(rating);
        rating.setShowroom(this);
    }

    // Getters and setters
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

    public List<Vehicle> getSamochody() {
        return samochody;
    }

    public void setSamochody(List<Vehicle> samochody) {
        this.samochody = samochody;
    }

    public List<Rating> getRatings() {
        return ratings;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
    }
}