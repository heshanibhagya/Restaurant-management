package com.sliit.restaurantmanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "vote_summary")
public class VoteSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer summaryId;

    private LocalDate date;

    private int happy;
    private int neutral;
    private int sad;

    public VoteSummary() {}

    public VoteSummary(LocalDate date, int happy, int neutral, int sad) {
        this.date = date;
        this.happy = happy;
        this.neutral = neutral;
        this.sad = sad;
    }

    // Getters and Setters

    public Integer getSummaryId() {
        return summaryId;
    }

    public void setSummaryId(Integer summaryId) {
        this.summaryId = summaryId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getHappy() {
        return happy;
    }

    public void setHappy(int happy) {
        this.happy = happy;
    }

    public int getNeutral() {
        return neutral;
    }

    public void setNeutral(int neutral) {
        this.neutral = neutral;
    }

    public int getSad() {
        return sad;
    }

    public void setSad(int sad) {
        this.sad = sad;
    }
}

