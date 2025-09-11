package org.kahoot.viewer.dto;

import jakarta.validation.constraints.NotNull;

public class ViewerAnswerRequest {
    @NotNull(message = "Quiz ID is required")
    private Long quizId;
    
    @NotNull(message = "Question ID is required")
    private Long questionId;
    
    @NotNull(message = "Answer is required")
    private String answer;
    
    private Long submissionTime; // Time in milliseconds when answer was submitted

    public ViewerAnswerRequest() {}

    public ViewerAnswerRequest(Long quizId, Long questionId, String answer, Long submissionTime) {
        this.quizId = quizId;
        this.questionId = questionId;
        this.answer = answer;
        this.submissionTime = submissionTime;
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public Long getSubmissionTime() {
        return submissionTime;
    }

    public void setSubmissionTime(Long submissionTime) {
        this.submissionTime = submissionTime;
    }
} 