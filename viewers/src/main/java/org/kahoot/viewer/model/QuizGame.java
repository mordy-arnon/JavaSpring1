package org.kahoot.viewer.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class QuizGame {
    private Long quizId;
    private String title;
    private String status; // WAITING, STARTED, FINISHED
    private LocalDateTime startedAt;
    private Long currentQuestionId;
    private String currentQuestionText;
    private List<String> currentQuestionOptions;
    private String currentCorrectAnswer;
    private LocalDateTime questionStartTime;
    private Integer questionTimeLimit; // in seconds
    private List<Long> questionOrder;
    private int currentQuestionIndex;
    private ConcurrentHashMap<String, ViewerSession> viewers; // sessionId -> ViewerSession

    public QuizGame() {
        this.viewers = new ConcurrentHashMap<>();
        this.questionOrder = new ArrayList<>();
        this.status = "WAITING";
        this.currentQuestionIndex = -1;
    }

    public QuizGame(Long quizId, String title) {
        this();
        this.quizId = quizId;
        this.title = title;
    }

    public void addViewer(ViewerSession viewer) {
        viewers.put(viewer.getSessionId(), viewer);
    }

    public void removeViewer(String sessionId) {
        viewers.remove(sessionId);
    }

    public ViewerSession getViewer(String sessionId) {
        return viewers.get(sessionId);
    }

    public List<ViewerSession> getAllViewers() {
        return new ArrayList<>(viewers.values());
    }

    public void startQuiz() {
        this.status = "STARTED";
        this.startedAt = LocalDateTime.now();
        this.currentQuestionIndex = 0;
    }

    public void nextQuestion(Long questionId, String questionText, List<String> options, String correctAnswer, Integer timeLimit) {
        this.currentQuestionId = questionId;
        this.currentQuestionText = questionText;
        this.currentQuestionOptions = options;
        this.currentCorrectAnswer = correctAnswer;
        this.questionStartTime = LocalDateTime.now();
        this.questionTimeLimit = timeLimit;
        this.currentQuestionIndex++;
    }

    public void finishQuiz() {
        this.status = "FINISHED";
    }

    public boolean isTimeUp() {
        if (questionStartTime == null || questionTimeLimit == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(questionStartTime.plusSeconds(questionTimeLimit));
    }

    // Getters and Setters
    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public Long getCurrentQuestionId() {
        return currentQuestionId;
    }

    public void setCurrentQuestionId(Long currentQuestionId) {
        this.currentQuestionId = currentQuestionId;
    }

    public LocalDateTime getQuestionStartTime() {
        return questionStartTime;
    }

    public void setQuestionStartTime(LocalDateTime questionStartTime) {
        this.questionStartTime = questionStartTime;
    }

    public Integer getQuestionTimeLimit() {
        return questionTimeLimit;
    }

    public void setQuestionTimeLimit(Integer questionTimeLimit) {
        this.questionTimeLimit = questionTimeLimit;
    }

    public List<Long> getQuestionOrder() {
        return questionOrder;
    }

    public void setQuestionOrder(List<Long> questionOrder) {
        this.questionOrder = questionOrder;
    }

    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }

    public void setCurrentQuestionIndex(int currentQuestionIndex) {
        this.currentQuestionIndex = currentQuestionIndex;
    }

    public ConcurrentHashMap<String, ViewerSession> getViewers() {
        return viewers;
    }

    public void setViewers(ConcurrentHashMap<String, ViewerSession> viewers) {
        this.viewers = viewers;
    }

    public String getCurrentQuestionText() {
        return currentQuestionText;
    }

    public void setCurrentQuestionText(String currentQuestionText) {
        this.currentQuestionText = currentQuestionText;
    }

    public List<String> getCurrentQuestionOptions() {
        return currentQuestionOptions;
    }

    public void setCurrentQuestionOptions(List<String> currentQuestionOptions) {
        this.currentQuestionOptions = currentQuestionOptions;
    }

    public String getCurrentCorrectAnswer() {
        return currentCorrectAnswer;
    }

    public void setCurrentCorrectAnswer(String currentCorrectAnswer) {
        this.currentCorrectAnswer = currentCorrectAnswer;
    }
} 