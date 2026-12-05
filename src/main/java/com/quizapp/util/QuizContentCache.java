package com.quizapp.util;

import com.quizapp.model.Option;
import com.quizapp.model.Question;
import com.quizapp.model.Quiz;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Thread-safe short-TTL read-through cache for quiz definitions, questions, and options.
 * Invalidated immediately on admin writes so edits are visible right away while handling
 * hundreds of concurrent students taking quizzes simultaneously.
 */
public final class QuizContentCache {

    private static final long TTL_MS = 30_000L;

    private static final class CacheEntry<T> {
        final T value;
        final long expiresAtMs;

        CacheEntry(T value, long expiresAtMs) {
            this.value = value;
            this.expiresAtMs = expiresAtMs;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiresAtMs;
        }
    }

    private static volatile CacheEntry<List<Quiz>> allQuizzesCache;
    private static final ConcurrentHashMap<Integer, CacheEntry<Quiz>> QUIZ_BY_ID = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, CacheEntry<List<Question>>> QUESTIONS_BY_QUIZ = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, CacheEntry<Map<Integer, List<Option>>>> OPTIONS_BY_QUIZ = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, CacheEntry<Map<Integer, Option>>> OPTION_MAP_BY_QUIZ = new ConcurrentHashMap<>();

    private QuizContentCache() {
    }

    public static List<Quiz> getOrLoadAllQuizzes(Supplier<List<Quiz>> loader) {
        CacheEntry<List<Quiz>> entry = allQuizzesCache;
        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }
        List<Quiz> loaded = Collections.unmodifiableList(loader.get());
        allQuizzesCache = new CacheEntry<>(loaded, System.currentTimeMillis() + TTL_MS);
        return loaded;
    }

    public static Quiz getOrLoadQuiz(int quizId, Supplier<Quiz> loader) {
        CacheEntry<Quiz> entry = QUIZ_BY_ID.get(quizId);
        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }
        Quiz loaded = loader.get();
        if (loaded != null) {
            QUIZ_BY_ID.put(quizId, new CacheEntry<>(loaded, System.currentTimeMillis() + TTL_MS));
        }
        return loaded;
    }

    public static List<Question> getOrLoadQuestions(int quizId, Supplier<List<Question>> loader) {
        CacheEntry<List<Question>> entry = QUESTIONS_BY_QUIZ.get(quizId);
        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }
        List<Question> loaded = Collections.unmodifiableList(loader.get());
        QUESTIONS_BY_QUIZ.put(quizId, new CacheEntry<>(loaded, System.currentTimeMillis() + TTL_MS));
        return loaded;
    }

    public static Map<Integer, List<Option>> getOrLoadOptionsGroupedByQuestion(
            int quizId, Supplier<Map<Integer, List<Option>>> loader) {
        CacheEntry<Map<Integer, List<Option>>> entry = OPTIONS_BY_QUIZ.get(quizId);
        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }
        Map<Integer, List<Option>> loaded = Collections.unmodifiableMap(loader.get());
        OPTIONS_BY_QUIZ.put(quizId, new CacheEntry<>(loaded, System.currentTimeMillis() + TTL_MS));
        return loaded;
    }

    public static Map<Integer, Option> getOrLoadOptionMapForQuiz(
            int quizId, Supplier<Map<Integer, Option>> loader) {
        CacheEntry<Map<Integer, Option>> entry = OPTION_MAP_BY_QUIZ.get(quizId);
        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }
        Map<Integer, Option> loaded = Collections.unmodifiableMap(loader.get());
        OPTION_MAP_BY_QUIZ.put(quizId, new CacheEntry<>(loaded, System.currentTimeMillis() + TTL_MS));
        return loaded;
    }

    public static void invalidateAll() {
        allQuizzesCache = null;
        QUIZ_BY_ID.clear();
        QUESTIONS_BY_QUIZ.clear();
        OPTIONS_BY_QUIZ.clear();
        OPTION_MAP_BY_QUIZ.clear();
    }
}
