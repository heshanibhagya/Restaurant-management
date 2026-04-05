package com.sliit.restaurantmanagement.repository;

import com.sliit.restaurantmanagement.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;

public interface VoteRepository extends JpaRepository<Vote, Integer> {

    long countBySentiment(String sentiment);

    List<Vote> findTop6ByOrderByCreatedAtDesc();

    @Query("SELECT HOUR(v.createdAt) as hour, v.sentiment as sentiment, COUNT(v) as count FROM Vote v GROUP BY HOUR(v.createdAt), v.sentiment ORDER BY HOUR(v.createdAt)")
    List<Map<String, Object>> getHourlySentimentCounts();
}

