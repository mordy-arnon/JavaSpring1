package org.kahoot.viewer.controller;

import org.kahoot.viewer.dto.QuizStatusResponse;
import org.kahoot.viewer.dto.ViewerJoinRequest;
import org.kahoot.viewer.model.QuizGame;
import org.kahoot.viewer.service.QuizGameService;
import org.kahoot.viewer.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/viewer")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ViewerRestController {

    @Autowired
    private QuizGameService quizGameService;
    
    @Autowired
    private AuthUtil authUtil;
    
    @Autowired
    private ViewerWebSocketController webSocketController;

    @PostMapping("/quiz/{quizId}/status")
    public ResponseEntity<QuizStatusResponse> checkQuizStatus(@PathVariable Long quizId) {
        try {
            var game = quizGameService.getGame(quizId);
            
            if (game == null) {
                return ResponseEntity.ok(new QuizStatusResponse(
                    false, false, false, "Quiz not found or not opened yet", "Unknown Quiz", null
                ));
            }

            boolean isOpen = "WAITING".equals(game.getStatus());
            boolean isStarted = "STARTED".equals(game.getStatus());
            boolean isFinished = "FINISHED".equals(game.getStatus());
            String message = switch (game.getStatus()) {
                case "WAITING" -> "Quiz is open for joining";
                case "STARTED" -> "Quiz has already started";
                case "FINISHED" -> "Quiz has finished";
                default -> "Unknown status";
            };

            // Calculate time left if there's a current question
            Integer timeLeft = null;
            if (game.getCurrentQuestionId() != null && game.getQuestionStartTime() != null && game.getQuestionTimeLimit() != null) {
                long elapsedSeconds = java.time.Duration.between(game.getQuestionStartTime(), java.time.LocalDateTime.now()).getSeconds();
                timeLeft = Math.max(0, game.getQuestionTimeLimit() - (int) elapsedSeconds);
            }

            return ResponseEntity.ok(new QuizStatusResponse(
                isOpen, isStarted, isFinished, message, game.getTitle(), 
                game.getCurrentQuestionId(), game.getCurrentQuestionText(), game.getCurrentQuestionOptions(), timeLeft
            ));

        } catch (Exception e) {
            return ResponseEntity.ok(new QuizStatusResponse(
                false, false, false, "Error checking quiz status: " + e.getMessage(), "Error", null
            ));
        }
    }

    @PostMapping("/quiz/{quizId}/join")
    public ResponseEntity<Map<String, Object>> joinQuiz(
            @PathVariable Long quizId, 
            @Valid @RequestBody ViewerJoinRequest joinRequest) {
        try {
            // Generate a unique session ID for this viewer
            String sessionId = UUID.randomUUID().toString();
            
            var viewerSession = quizGameService.joinGame(quizId, sessionId, joinRequest.getName());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "sessionId", sessionId,
                "message", "Successfully joined the quiz",
                "quizId", quizId,
                "name", joinRequest.getName()
            ));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "Failed to join quiz: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/quiz/{quizId}/viewers")
    public ResponseEntity<Map<String, Object>> getViewers(@PathVariable Long quizId) {
        try {
            var viewers = quizGameService.getViewers(quizId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "viewers", viewers.stream().map(viewer -> Map.of(
                    "sessionId", viewer.getSessionId(),
                    "name", viewer.getName(),
                    "totalScore", viewer.getTotalScore(),
                    "joinedAt", viewer.getJoinedAt(),
                    "status", viewer.getConnectionStatus()
                )).toList(),
                "count", viewers.size()
            ));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "Failed to get viewers: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/quiz/{quizId}/open")
    public ResponseEntity<Map<String, Object>> openQuiz(
            @PathVariable Long quizId,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        try {
            // Verify user is authenticated
            if (!authUtil.isAuthenticated(httpRequest)) {
                return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Authentication required"
                ));
            }
            
            String title = request.getOrDefault("title", "Quiz " + quizId);
            
            // Create or get the game
            QuizGame game = quizGameService.createOrGetGame(quizId, title);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Quiz opened for viewers",
                "quizId", game.getQuizId(),
                "title", game.getTitle()
            ));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "Failed to open quiz: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/quiz/{quizId}/start")
    public ResponseEntity<Map<String, Object>> startQuiz(
            @PathVariable Long quizId,
            HttpServletRequest request) {
        try {
            // Verify user is authenticated
            if (!authUtil.isAuthenticated(request)) {
                return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Authentication required"
                ));
            }
            
            quizGameService.startQuiz(quizId);
            
            // Broadcast quiz start to all viewers
            webSocketController.broadcastQuizUpdate(quizId, "QUIZ_STARTED", Map.of(
                "quizId", quizId,
                "message", "Quiz has started"
            ));
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Quiz started",
                "quizId", quizId
            ));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "Failed to start quiz: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/quiz/{quizId}/question/{questionId}")
    public ResponseEntity<Map<String, Object>> nextQuestion(
            @PathVariable Long quizId, 
            @PathVariable Long questionId,
            @RequestBody Map<String, Object> questionData,
            HttpServletRequest request) {
        try {
            // Verify user is authenticated
            if (!authUtil.isAuthenticated(request)) {
                return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Authentication required"
                ));
            }
            
            // Extract question data
            String questionText = (String) questionData.get("question");
            @SuppressWarnings("unchecked")
            java.util.List<String> options = (java.util.List<String>) questionData.get("options");
            String correctAnswer = (String) questionData.get("correctAnswer");
            Integer timeLimit = (Integer) questionData.get("timeLimit");
            
            quizGameService.nextQuestion(quizId, questionId, questionText, options, correctAnswer, timeLimit);
            
            // Broadcast new question to all viewers via WebSocket
            Map<String, Object> questionPayload = Map.of(
                "questionId", questionId,
                "question", questionText,
                "options", options,
                "correctAnswer", correctAnswer,
                "timeLimit", timeLimit
            );
            
            webSocketController.broadcastNewQuestion(quizId, questionPayload);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Question started",
                "quizId", quizId,
                "questionId", questionId
            ));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "Failed to start question: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/quiz/{quizId}/finish")
    public ResponseEntity<Map<String, Object>> finishQuiz(
            @PathVariable Long quizId,
            HttpServletRequest request) {
        try {
            // Verify user is authenticated
            if (!authUtil.isAuthenticated(request)) {
                return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Authentication required"
                ));
            }
            
            quizGameService.finishQuiz(quizId);
            
            // Broadcast quiz finish to all viewers
            webSocketController.broadcastQuizUpdate(quizId, "QUIZ_FINISHED", Map.of(
                "quizId", quizId,
                "message", "Quiz has finished"
            ));
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Quiz finished",
                "quizId", quizId
            ));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "Failed to finish quiz: " + e.getMessage()
            ));
        }
    }
} 