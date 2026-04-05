package com.sliit.restaurantmanagement.repository;

import com.sliit.restaurantmanagement.entity.VoteSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VoteSummaryRepository extends JpaRepository<VoteSummary, Integer> {
    Optional<VoteSummary> findByDate(LocalDate date);
    List<VoteSummary> findByDateBetween(LocalDate start, LocalDate end);
}


