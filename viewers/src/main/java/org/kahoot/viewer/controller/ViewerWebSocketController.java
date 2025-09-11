package org.kahoot.viewer.controller;

import org.kahoot.viewer.dto.ViewerAnswerRequest;
import org.kahoot.viewer.service.QuizGameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class ViewerWebSocketController {

    @Autowired
    private QuizGameService quizGameService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/quiz/{quizId}/join")
    @SendTo("/topic/quiz/{quizId}/viewers")
    public Map<String, Object> joinQuiz(@DestinationVariable Long quizId, Map<String, String> joinRequest) {
        try {
            String sessionId = joinRequest.get("sessionId");
            String name = joinRequest.get("name");
            
            var viewerSession = quizGameService.joinGame(quizId, sessionId, name);
            
            return Map.of(
                "type", "VIEWER_JOINED",
                "sessionId", sessionId,
                "name", name,
                "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            return Map.of(
                "type", "ERROR",
                "message", e.getMessage(),
                "timestamp", System.currentTimeMillis()
            );
        }
    }

    @MessageMapping("/quiz/{quizId}/answer")
    public void submitAnswer(@DestinationVariable Long quizId, ViewerAnswerRequest answerRequest) {
        try {
            String sessionId = answerRequest.getQuizId().toString(); // You might want to pass sessionId differently
            
            quizGameService.submitAnswer(
                quizId, 
                sessionId, 
                answerRequest.getQuestionId(), 
                answerRequest.getAnswer(), 
                answerRequest.getSubmissionTime()
            );

            // Send confirmation back to the specific viewer
            messagingTemplate.convertAndSend(
                "/queue/quiz/" + quizId + "/viewer/" + sessionId,
                Map.of(
                    "type", "ANSWER_SUBMITTED",
                    "questionId", answerRequest.getQuestionId(),
                    "timestamp", System.currentTimeMillis()
                )
            );

        } catch (Exception e) {
            // Send error back to the specific viewer
            messagingTemplate.convertAndSend(
                "/queue/quiz/" + quizId + "/error",
                Map.of(
                    "type", "ERROR",
                    "message", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
                )
            );
        }
    }

    @SubscribeMapping("/quiz/{quizId}/status")
    public Map<String, Object> getQuizStatus(@DestinationVariable Long quizId) {
        var game = quizGameService.getGame(quizId);
        if (game == null) {
            return Map.of(
                "type", "ERROR",
                "message", "Quiz not found",
                "timestamp", System.currentTimeMillis()
            );
        }

        return Map.of(
            "type", "QUIZ_STATUS",
            "status", game.getStatus(),
            "title", game.getTitle(),
            "currentQuestion", game.getCurrentQuestionId(),
            "viewerCount", game.getAllViewers().size(),
            "timestamp", System.currentTimeMillis()
        );
    }

    // Method to broadcast quiz updates from the main server
    public void broadcastQuizUpdate(Long quizId, String updateType, Object data) {
        messagingTemplate.convertAndSend(
            "/topic/quiz/" + quizId + "/updates",
            Map.of(
                "type", updateType,
                "data", data,
                "timestamp", System.currentTimeMillis()
            )
        );
    }

    // Method to broadcast new question
    public void broadcastNewQuestion(Long quizId, Object questionData) {
        messagingTemplate.convertAndSend(
            "/topic/quiz/" + quizId + "/question",
            Map.of(
                "type", "NEW_QUESTION",
                "question", questionData,
                "timestamp", System.currentTimeMillis()
            )
        );
    }

    // Method to broadcast quiz results
    public void broadcastResults(Long quizId, Object results) {
        messagingTemplate.convertAndSend(
            "/topic/quiz/" + quizId + "/results",
            Map.of(
                "type", "QUIZ_RESULTS",
                "results", results,
                "timestamp", System.currentTimeMillis()
            )
        );
    }
} 