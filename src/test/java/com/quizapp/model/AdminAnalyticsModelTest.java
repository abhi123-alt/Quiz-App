package com.quizapp.model;

import org.junit.Test;

import java.sql.Timestamp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AdminAnalyticsModelTest {

    @Test
    public void quizAttemptDetailComputesPercentageSafely() {
        QuizAttemptDetail detail = new QuizAttemptDetail();
        detail.setScore(4);
        detail.setTotalQuestions(5);
        assertEquals(80.0, detail.getPercentage(), 0.001);

        QuizAttemptDetail zeroTotal = new QuizAttemptDetail();
        zeroTotal.setScore(3);
        zeroTotal.setTotalQuestions(0);
        assertEquals(0.0, zeroTotal.getPercentage(), 0.001);
    }

    @Test
    public void quizMaxResultStoresTopScorersAndMetrics() {
        QuizMaxResult result = new QuizMaxResult();
        result.setQuizId(1);
        result.setTitle("Java Basics");
        result.setTotalAttempts(6);
        result.setMaxScore(5);
        result.setMaxTotalQuestions(5);
        result.setMaxPercentage(100.0);
        result.setAveragePercentage(75.5);

        QuizMaxResult.TopScorer scorer = new QuizMaxResult.TopScorer();
        scorer.setUserId(2);
        scorer.setName("Abhishek");
        scorer.setEmail("abhishek@gmail.com");
        scorer.setScore(5);
        scorer.setTotalQuestions(5);
        scorer.setPercentage(100.0);
        scorer.setStartedAt(new Timestamp(System.currentTimeMillis()));
        result.getTopScorers().add(scorer);

        assertEquals(1, result.getTopScorers().size());
        assertEquals("abhishek@gmail.com", result.getTopScorers().get(0).getEmail());
        assertTrue(result.getMaxPercentage() == 100.0);
    }

    @Test
    public void userPerformanceSummaryStoresFields() {
        UserPerformanceSummary summary = new UserPerformanceSummary();
        summary.setUserId(4);
        summary.setName("Test User");
        summary.setEmail("testuser@gmail.com");
        summary.setRole("User");
        summary.setTotalAttempts(3);
        summary.setBestPercentage(90.0);
        summary.setAveragePercentage(72.5);
        summary.setMaxScore(9);

        assertEquals("testuser@gmail.com", summary.getEmail());
        assertEquals(3, summary.getTotalAttempts());
        assertEquals(9, summary.getMaxScore());
        assertEquals(90.0, summary.getBestPercentage(), 0.001);
        assertEquals(72.5, summary.getAveragePercentage(), 0.001);
    }
}
