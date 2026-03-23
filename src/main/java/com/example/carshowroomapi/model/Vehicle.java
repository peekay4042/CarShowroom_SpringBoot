package com.example.carshowroomapi.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "vehicles")
public class Vehicle implements Comparable<Vehicle> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String marka;
    private String model;

    @Enumerated(EnumType.STRING)
    private ItemCondition stan;

    private double cena;
    private double przebieg;
    private int rokProdukcji;
    private double pojemnoscSilnika;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showroom_id")
    private CarShowroom showroom;

    public Vehicle() {
    }

    public Vehicle(String marka, String model, ItemCondition stan, double cena, double przebieg, int rokProdukcji, double pojemnoscSilnika) {
        this.marka = marka;
        this.model = model;
        this.stan = stan;
        this.cena = cena;
        this.rokProdukcji = rokProdukcji;
        this.przebieg = przebieg;
        this.pojemnoscSilnika = pojemnoscSilnika;
    }

    public void print() {
        System.out.println(marka + " " + model + ", Stan: " + stan + ", Cena: " + cena + ", Rok: " + rokProdukcji + ", Przebieg: " + przebieg + " km, Silnik: " + pojemnoscSilnika + "L");
    }

    @Override
    public int compareTo(Vehicle other) {
        return this.marka.compareTo(other.marka);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vehicle vehicle = (Vehicle) obj;
        return Double.compare(vehicle.cena, cena) == 0 &&
                rokProdukcji == vehicle.rokProdukcji &&
                Double.compare(vehicle.przebieg, przebieg) == 0 &&
                Double.compare(vehicle.pojemnoscSilnika, pojemnoscSilnika) == 0 &&
                marka.equals(vehicle.marka) &&
                model.equals(vehicle.model) &&
                stan == vehicle.stan;
    }

    @Override
    public int hashCode() {
        return Objects.hash(marka, model, stan, cena, przebieg, rokProdukcji, pojemnoscSilnika);
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMarka() {
        return marka;
    }

    public void setMarka(String marka) {
        this.marka = marka;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public ItemCondition getStan() {
        return stan;
    }

    public void setStan(ItemCondition stan) {
        this.stan = stan;
    }

    public double getCena() {
        return cena;
    }

    public void setCena(double cena) {
        this.cena = cena;
    }

    public double getPrzebieg() {
        return przebieg;
    }

    public void setPrzebieg(double przebieg) {
        this.przebieg = przebieg;
    }

    public int getRokProdukcji() {
        return rokProdukcji;
    }

    public void setRokProdukcji(int rokProdukcji) {
        this.rokProdukcji = rokProdukcji;
    }

    public double getPojemnoscSilnika() {
        return pojemnoscSilnika;
    }

    public void setPojemnoscSilnika(double pojemnoscSilnika) {
        this.pojemnoscSilnika = pojemnoscSilnika;
    }

    public CarShowroom getShowroom() {
        return showroom;
    }

    public void setShowroom(CarShowroom showroom) {
        this.showroom = showroom;
    }
}