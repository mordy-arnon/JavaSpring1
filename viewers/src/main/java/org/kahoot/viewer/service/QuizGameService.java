package org.kahoot.viewer.service;

import org.kahoot.viewer.model.QuizGame;
import org.kahoot.viewer.model.ViewerSession;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class QuizGameService {
    
    private final ConcurrentHashMap<Long, QuizGame> activeGames = new ConcurrentHashMap<>();
    
    public QuizGame createOrGetGame(Long quizId, String title) {
        return activeGames.computeIfAbsent(quizId, id -> new QuizGame(id, title));
    }
    
    public QuizGame getGame(Long quizId) {
        return activeGames.get(quizId);
    }
    
    public ViewerSession joinGame(Long quizId, String sessionId, String name) {
        QuizGame game = activeGames.get(quizId);
        if (game == null) {
            throw new IllegalArgumentException("Quiz not found or not open for viewers");
        }
        
        if (!"WAITING".equals(game.getStatus())) {
            throw new IllegalStateException("Quiz has already started or finished");
        }
        
        ViewerSession session = new ViewerSession(sessionId, quizId, name);
        game.addViewer(session);
        return session;
    }
    
    public void removeViewer(Long quizId, String sessionId) {
        QuizGame game = activeGames.get(quizId);
        if (game != null) {
            game.removeViewer(sessionId);
        }
    }
    
    public List<ViewerSession> getViewers(Long quizId) {
        QuizGame game = activeGames.get(quizId);
        return game != null ? game.getAllViewers() : List.of();
    }
    
    public void startQuiz(Long quizId) {
        QuizGame game = activeGames.get(quizId);
        if (game != null) {
            game.startQuiz();
        }
    }
    
    public void nextQuestion(Long quizId, Long questionId, String questionText, java.util.List<String> options, String correctAnswer, Integer timeLimit) {
        QuizGame game = activeGames.get(quizId);
        if (game != null) {
            game.nextQuestion(questionId, questionText, options, correctAnswer, timeLimit);
        }
    }
    
    public void finishQuiz(Long quizId) {
        QuizGame game = activeGames.get(quizId);
        if (game != null) {
            game.finishQuiz();
        }
    }
    
    public void submitAnswer(Long quizId, String sessionId, Long questionId, String answer, Long submissionTime) {
        QuizGame game = activeGames.get(quizId);
        if (game == null) {
            throw new IllegalArgumentException("Quiz not found");
        }
        
        ViewerSession viewer = game.getViewer(sessionId);
        if (viewer == null) {
            throw new IllegalArgumentException("Viewer session not found");
        }
        
        // Calculate score based on correctness and speed
        // This is a simplified scoring - you can make it more sophisticated
        int score = calculateScore(answer, submissionTime, game.getQuestionStartTime(), game.getQuestionTimeLimit());
        viewer.addScore(questionId, score);
    }
    
    private int calculateScore(String answer, Long submissionTime, java.time.LocalDateTime questionStartTime, Integer timeLimit) {
        // Simplified scoring logic
        // In a real implementation, you'd need to check against the correct answer from the main server
        // For now, assume all answers are correct and score based on speed
        
        if (questionStartTime == null || timeLimit == null) {
            return 0;
        }
        
        long secondsElapsed = java.time.Duration.between(questionStartTime, java.time.LocalDateTime.now()).getSeconds();
        int maxScore = 1000;
        
        // Score decreases as time passes
        double timeRatio = (double) secondsElapsed / timeLimit;
        int speedBonus = (int) (maxScore * (1.0 - timeRatio));
        
        return Math.max(100, speedBonus); // Minimum 100 points for correct answer
    }
    
    public void closeGame(Long quizId) {
        activeGames.remove(quizId);
    }
    
    public boolean isGameActive(Long quizId) {
        return activeGames.containsKey(quizId);
    }
} 