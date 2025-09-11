package org.kahoot.viewer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ViewerJoinRequest {
    @NotNull(message = "Quiz ID is required")
    private Long quizId;
    
    @NotBlank(message = "Name is required")
    private String name;

    public ViewerJoinRequest() {}

    public ViewerJoinRequest(Long quizId, String name) {
        this.quizId = quizId;
        this.name = name;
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
} 