package org.kahoot.viewer.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class ViewerSession {
    private String sessionId;
    private Long quizId;
    private String name;
    private LocalDateTime joinedAt;
    private int totalScore;
    private Map<Long, Integer> questionScores; // questionId -> score
    private String connectionStatus;

    public ViewerSession() {
        this.questionScores = new HashMap<>();
        this.totalScore = 0;
        this.connectionStatus = "CONNECTED";
        this.joinedAt = LocalDateTime.now();
    }

    public ViewerSession(String sessionId, Long quizId, String name) {
        this();
        this.sessionId = sessionId;
        this.quizId = quizId;
        this.name = name;
    }

    public void addScore(Long questionId, int score) {
        questionScores.put(questionId, score);
        totalScore += score;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public Map<Long, Integer> getQuestionScores() {
        return questionScores;
    }

    public void setQuestionScores(Map<Long, Integer> questionScores) {
        this.questionScores = questionScores;
    }

    public String getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(String connectionStatus) {
        this.connectionStatus = connectionStatus;
    }
} 