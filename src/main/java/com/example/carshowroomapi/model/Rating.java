package com.example.carshowroomapi.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "ratings")
public class Rating implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int score;
    private String description;
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showroom_id", nullable = false)
    private CarShowroom showroom;

    public Rating() {
    }

    public Rating(int score, String description, CarShowroom showroom) {
        if (score < 0 || score > 5) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 5");
        }
        this.score = score;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.showroom = showroom;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        if (score < 0 || score > 5) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 5");
        }
        this.score = score;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CarShowroom getShowroom() {
        return showroom;
    }

    public void setShowroom(CarShowroom showroom) {
        this.showroom = showroom;
    }

    @Override
    public String toString() {
        return "Rating{" +
                "id=" + id +
                ", Ocena: " + score +
                ", Data wystawienia: " + createdAt +
                ", Opis: '" + description + '\'' +
                '}';
    }
}