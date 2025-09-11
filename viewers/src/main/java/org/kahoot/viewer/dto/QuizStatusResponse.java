package org.kahoot.viewer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class QuizStatusResponse {
    @JsonProperty("isOpen")
    private boolean isOpen;
    @JsonProperty("isStarted") 
    private boolean isStarted;
    @JsonProperty("isFinished")
    private boolean isFinished;
    private String message;
    private String quizTitle;
    private Long currentQuestion;
    private String currentQuestionText;
    private java.util.List<String> currentQuestionOptions;
    private Integer timeLeft;

    public QuizStatusResponse() {}

    public QuizStatusResponse(boolean isOpen, boolean isStarted, String message, String quizTitle) {
        this.isOpen = isOpen;
        this.isStarted = isStarted;
        this.isFinished = false;
        this.message = message;
        this.quizTitle = quizTitle;
        this.currentQuestion = null;
    }

    public QuizStatusResponse(boolean isOpen, boolean isStarted, boolean isFinished, String message, String quizTitle, Long currentQuestion) {
        this.isOpen = isOpen;
        this.isStarted = isStarted;
        this.isFinished = isFinished;
        this.message = message;
        this.quizTitle = quizTitle;
        this.currentQuestion = currentQuestion;
        this.currentQuestionText = null;
        this.currentQuestionOptions = null;
        this.timeLeft = null;
    }

    public QuizStatusResponse(boolean isOpen, boolean isStarted, boolean isFinished, String message, String quizTitle, 
                             Long currentQuestion, String currentQuestionText, java.util.List<String> currentQuestionOptions, Integer timeLeft) {
        this.isOpen = isOpen;
        this.isStarted = isStarted;
        this.isFinished = isFinished;
        this.message = message;
        this.quizTitle = quizTitle;
        this.currentQuestion = currentQuestion;
        this.currentQuestionText = currentQuestionText;
        this.currentQuestionOptions = currentQuestionOptions;
        this.timeLeft = timeLeft;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean isOpen) {
        this.isOpen = isOpen;
    }

    public boolean isStarted() {
        return isStarted;
    }

    public void setStarted(boolean isStarted) {
        this.isStarted = isStarted;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getQuizTitle() {
        return quizTitle;
    }

    public void setQuizTitle(String quizTitle) {
        this.quizTitle = quizTitle;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public void setFinished(boolean isFinished) {
        this.isFinished = isFinished;
    }

    public Long getCurrentQuestion() {
        return currentQuestion;
    }

    public void setCurrentQuestion(Long currentQuestion) {
        this.currentQuestion = currentQuestion;
    }

    public String getCurrentQuestionText() {
        return currentQuestionText;
    }

    public void setCurrentQuestionText(String currentQuestionText) {
        this.currentQuestionText = currentQuestionText;
    }

    public java.util.List<String> getCurrentQuestionOptions() {
        return currentQuestionOptions;
    }

    public void setCurrentQuestionOptions(java.util.List<String> currentQuestionOptions) {
        this.currentQuestionOptions = currentQuestionOptions;
    }

    public Integer getTimeLeft() {
        return timeLeft;
    }

    public void setTimeLeft(Integer timeLeft) {
        this.timeLeft = timeLeft;
    }
} 