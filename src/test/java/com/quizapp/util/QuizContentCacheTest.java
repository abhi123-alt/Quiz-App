package com.quizapp.util;

import com.quizapp.model.Quiz;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;

public class QuizContentCacheTest {

    @Before
    public void clearCache() {
        QuizContentCache.invalidateAll();
    }

    @Test
    public void cachesReadsAndInvalidatesOnWrite() {
        AtomicInteger loads = new AtomicInteger(0);
        Quiz quiz = new Quiz();
        quiz.setQuiz_id(1);
        quiz.setTitle("Java Concurrency");

        for (int i = 0; i < 100; i++) {
            List<Quiz> result = QuizContentCache.getOrLoadAllQuizzes(() -> {
                loads.incrementAndGet();
                return Collections.singletonList(quiz);
            });
            assertEquals(1, result.size());
        }
        assertEquals(1, loads.get());

        QuizContentCache.invalidateAll();
        QuizContentCache.getOrLoadAllQuizzes(() -> {
            loads.incrementAndGet();
            return Collections.singletonList(quiz);
        });
        assertEquals(2, loads.get());
    }
}
