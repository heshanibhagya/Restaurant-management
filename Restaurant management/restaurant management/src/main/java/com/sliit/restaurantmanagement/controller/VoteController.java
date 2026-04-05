package com.sliit.restaurantmanagement.controller;

import com.sliit.restaurantmanagement.entity.Pod;
import com.sliit.restaurantmanagement.entity.Vote;
import com.sliit.restaurantmanagement.entity.VoteSummary;
import com.sliit.restaurantmanagement.repository.PodRepository;
import com.sliit.restaurantmanagement.repository.VoteRepository;
import com.sliit.restaurantmanagement.repository.VoteSummaryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Enable CORS for all origins
public class VoteController {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private PodRepository podRepository;

    @Autowired
    private VoteSummaryRepository voteSummaryRepository;

    public static class VoteRequest {
        public Integer pod_id;
        public String sentiment;
    }

    @PostMapping("/votes")
    public ResponseEntity<?> addVote(@RequestBody VoteRequest request) {
        if (request.sentiment == null ||
                !(request.sentiment.equalsIgnoreCase("happy") ||
                        request.sentiment.equalsIgnoreCase("neutral") ||
                        request.sentiment.equalsIgnoreCase("sad"))) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid sentiment value. Allowed values are 'happy', 'neutral', or 'sad'."));
        }

        Pod pod = podRepository.findById(request.pod_id).orElse(null);
        if (pod == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Pod not found with id " + request.pod_id));
        }

        Vote vote = new Vote();
        vote.setPod(pod);
        vote.setSentiment(request.sentiment);
        voteRepository.save(vote);

        // Update summary
        LocalDate today = LocalDate.now();
        VoteSummary summary = voteSummaryRepository.findByDate(today)
                .orElse(new VoteSummary(today, 0, 0, 0));

        if ("happy".equalsIgnoreCase(request.sentiment)) {
            summary.setHappy(summary.getHappy() + 1);
        } else if ("neutral".equalsIgnoreCase(request.sentiment)) {
            summary.setNeutral(summary.getNeutral() + 1);
        } else if ("sad".equalsIgnoreCase(request.sentiment)) {
            summary.setSad(summary.getSad() + 1);
        }
        voteSummaryRepository.save(summary);

        return ResponseEntity.ok(Map.of("message", "Vote saved"));
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        // Fetch all-time stats from the aggregated summary table for performance
        List<VoteSummary> summaries = voteSummaryRepository.findAll();
        
        long happy = 0;
        long neutral = 0;
        long sad = 0;
        
        for (VoteSummary s : summaries) {
            happy += s.getHappy();
            neutral += s.getNeutral();
            sad += s.getSad();
        }
        
        long total = happy + neutral + sad;

        double happyRate = total == 0 ? 0 : ((double) happy / total) * 100;
        double score = total == 0 ? 0 : (((double) happy + (double) neutral * 0.5) / total) * 100;

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("happy", happy);
        stats.put("neutral", neutral);
        stats.put("sad", sad);
        stats.put("happyRate", Math.round(happyRate * 100.0) / 100.0);
        stats.put("score", Math.round(score * 100.0) / 100.0);

        return stats;
    }

    @GetMapping("/stats/today")
    public Map<String, Object> getTodayStats() {
        LocalDate today = LocalDate.now();
        VoteSummary summary = voteSummaryRepository.findByDate(today).orElse(null);
        
        long happy = 0;
        long neutral = 0;
        long sad = 0;
        
        if (summary != null) {
            happy = summary.getHappy();
            neutral = summary.getNeutral();
            sad = summary.getSad();
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("happy", happy);
        stats.put("neutral", neutral);
        stats.put("sad", sad);
        
        return stats;
    }

    @GetMapping("/feed")
    public List<Vote> getFeed() {
        return voteRepository.findTop6ByOrderByCreatedAtDesc();
    }

    @GetMapping("/ping")
    public String ping() {
        return "Pong " + LocalDateTime.now();
    }

    /**
     * Simple GET endpoint for ESP32 hardware to submit votes.
     * URL: /api/add-vote?pod_id=1&sentiment=happy
     */
    @GetMapping("/add-vote")
    public String addVoteSimple(
            @RequestHeader(value = "X-API-KEY", required = false) String apiKey,
            @RequestParam Integer pod_id, 
            @RequestParam String sentiment) {
        
        // API Key Security Check
        if (apiKey == null || !"HeshaniIoT2026".equals(apiKey)) {
            return "Unauthorized";
        }

        try {
            // 1. Find the Pod
            Pod pod = podRepository.findById(pod_id).orElse(null);
            if (pod == null) return "Error: Pod not found";

            // 2. Save new Vote
            Vote vote = new Vote();
            vote.setPod(pod);
            vote.setSentiment(sentiment.toLowerCase());
            voteRepository.save(vote);

            // 3. Update VoteSummary for the current date
            LocalDate today = LocalDate.now();
            VoteSummary summary = voteSummaryRepository.findByDate(today)
                    .orElse(new VoteSummary(today, 0, 0, 0));

            if ("happy".equalsIgnoreCase(sentiment)) summary.setHappy(summary.getHappy() + 1);
            else if ("neutral".equalsIgnoreCase(sentiment)) summary.setNeutral(summary.getNeutral() + 1);
            else if ("sad".equalsIgnoreCase(sentiment)) summary.setSad(summary.getSad() + 1);

            voteSummaryRepository.save(summary);

            return "Success";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @DeleteMapping("/delete-vote/{id}")
    @Transactional
    public ResponseEntity<?> deleteVote(@PathVariable Integer id) {
        try {
            Vote vote = voteRepository.findById(id).orElse(null);
            if (vote == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Vote not found"));
            }

            // Decrement VoteSummary to keep stats accurate
            if (vote.getCreatedAt() != null) {
                LocalDate voteDate = vote.getCreatedAt().toLocalDate();
                VoteSummary summary = voteSummaryRepository.findByDate(voteDate).orElse(null);
                
                if (summary != null) {
                    String sentiment = vote.getSentiment();
                    if ("happy".equalsIgnoreCase(sentiment) && summary.getHappy() > 0) {
                        summary.setHappy(summary.getHappy() - 1);
                    } else if ("neutral".equalsIgnoreCase(sentiment) && summary.getNeutral() > 0) {
                        summary.setNeutral(summary.getNeutral() - 1);
                    } else if ("sad".equalsIgnoreCase(sentiment) && summary.getSad() > 0) {
                        summary.setSad(summary.getSad() - 1);
                    }
                    voteSummaryRepository.save(summary);
                }
            }

            voteRepository.delete(vote);
            return ResponseEntity.ok(Map.of("message", "Vote deleted successfully", "id", id));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to delete feedback: " + e.getMessage()));
        }
    }

    /**
     * Weekly happiness trend for the Sentiment Dashboard chart.
     * Returns labels (Mon-Sun) and happiness rates (%) for the last 7 days.
     */
    @GetMapping("/sentiment-weekly")
    public Map<String, Object> getWeeklyHappiness() {
        LocalDate today = LocalDate.now();

        LocalDate weekStart = today.minusDays(6);
        List<VoteSummary> summaries = voteSummaryRepository.findByDateBetween(weekStart, today);

        // Build a map from date -> VoteSummary for fast lookup
        Map<LocalDate, VoteSummary> byDate = new HashMap<>();
        for (VoteSummary s : summaries) byDate.put(s.getDate(), s);

        String[] dayNames = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        List<String> labels = new java.util.ArrayList<>();
        List<Double> rates  = new java.util.ArrayList<>();

        for (int i = 0; i <= 6; i++) {
            LocalDate d = weekStart.plusDays(i);
            labels.add(dayNames[d.getDayOfWeek().getValue() - 1]); // 1=Mon
            VoteSummary s = byDate.get(d);
            if (s != null) {
                long total = s.getHappy() + s.getNeutral() + s.getSad();
                double rate = total > 0 ? ((double) s.getHappy() / total) * 100 : 0;
                rates.add(Math.round(rate * 100.0) / 100.0);
            } else {
                rates.add(0.0);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("rates", rates);
        return result;
    }
}