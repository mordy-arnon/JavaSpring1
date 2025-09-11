package org.kahoot.builder.controllers;

import io.swagger.v3.oas.annotations.Operation;
import org.kahoot.builder.repository.*;
import org.kahoot.builder.entity.*;
import org.kahoot.builder.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class QuizRestController {

    private static final Logger log = LoggerFactory.getLogger(QuizRestController.class);

    @Autowired
    private QuizRepository quizRepository;
    
    @Autowired
    private QuizQuestionRepository questionRepository;
    
    @Autowired
    private AuthUtil authUtil;

    // QUIZ ENDPOINTS
    
    @Operation(summary = "Get my quizzes", description = "Retrieve all active quizzes owned by the current user")
    @GetMapping("/quiz")
    public ResponseEntity<?> getMyQuizzes(HttpServletRequest request) {
        log.info("📥 REQUEST: GET /api/quiz - Get my quizzes");
        
        try {
            // Get current user ID from JWT token
            Long currentUserId = authUtil.getCurrentUserId(request);
            log.info("🔍 Getting quizzes for user ID: {}", currentUserId);
            
            List<Quiz> quizzes = quizRepository.findByOwnerIdAndIsActiveTrue(currentUserId);
            
            // Populate questions for each quiz
            for (Quiz quiz : quizzes) {
                List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrder(quiz.getId());
                quiz.setQuestions(questions);
            }
            
            log.info("✅ RESPONSE: Found {} quizzes for user {}", quizzes.size(), currentUserId);
            return ResponseEntity.ok(quizzes);
            
        } catch (Exception e) {
            log.error("❌ Error getting user quizzes: {}", e.getMessage());
            return ResponseEntity.status(401).body(new ApiError("Authentication required: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get quiz by ID", description = "Retrieve a specific quiz by ID (only if owned by current user)")
    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<?> getQuiz(@PathVariable Long quizId, HttpServletRequest request) {
        log.info("📥 REQUEST: GET /api/quiz/{} - Get quiz by ID", quizId);
        
        try {
            // Get current user ID from JWT token
            Long currentUserId = authUtil.getCurrentUserId(request);
            log.info("🔍 Getting quiz {} for user ID: {}", quizId, currentUserId);
            
            Optional<Quiz> quiz = quizRepository.findById(quizId);
            if (quiz.isEmpty()) {
                log.info("❌ RESPONSE: Quiz not found for ID: {}", quizId);
                return ResponseEntity.notFound().build();
            }
            
            Quiz foundQuiz = quiz.get();
            
            // Check if the current user owns this quiz
            if (!foundQuiz.getOwnerId().equals(currentUserId)) {
                log.info("❌ RESPONSE: User {} is not authorized to access quiz {}", currentUserId, quizId);
                return ResponseEntity.status(403).body(new ApiError("You are not authorized to access this quiz"));
            }
            
            // Populate questions for this quiz
            List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrder(quizId);
            foundQuiz.setQuestions(questions);
            
            log.info("✅ RESPONSE: Found quiz: {} with {} questions", foundQuiz.getTitle(), questions.size());
            return ResponseEntity.ok(foundQuiz);
            
        } catch (RuntimeException e) {
            log.error("❌ Authentication error getting quiz: {}", e.getMessage());
            return ResponseEntity.status(401).body(new ApiError("Authentication required: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Create new quiz", description = "Create a new quiz")
    @PostMapping("/quiz")
    public ResponseEntity<?> createQuiz(@Valid @RequestBody CreateQuizRequest request, HttpServletRequest httpRequest) {
        log.info("📥 REQUEST: POST /api/quiz - Create new quiz: title='{}', description='{}'", 
                request.getTitle(), request.getDescription());
        try {
            // Get current user ID from JWT token
            Long currentUserId = authUtil.getCurrentUserId(httpRequest);
            log.info("🔍 Creating quiz for user ID: {}", currentUserId);
            
            Quiz quiz = new Quiz(request.getTitle(), request.getDescription(), currentUserId);
            Quiz savedQuiz = quizRepository.save(quiz);
            log.info("💾 Quiz saved: {}", savedQuiz);
            
            // Log all quizzes in database after save
            List<Quiz> allQuizzes = quizRepository.findAll();
            log.info("📊 ALL QUIZZES IN DB AFTER SAVE ({} total):", allQuizzes.size());
            for (Quiz q : allQuizzes) {
                log.info("  - {}", q);
            }
            
            return ResponseEntity.ok(savedQuiz);
        } catch (RuntimeException e) {
            log.error("❌ Authentication error creating quiz: {}", e.getMessage());
            return ResponseEntity.status(401).body(new ApiError("Authentication required: " + e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Error creating quiz: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new ApiError("Failed to create quiz: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Update quiz", description = "Update an existing quiz (only if owned by current user)")
    @PostMapping("/quiz/{quizId}")
    public ResponseEntity<?> updateQuiz(@PathVariable Long quizId, @Valid @RequestBody CreateQuizRequest request, HttpServletRequest httpRequest) {
        log.info("📥 REQUEST: POST /api/quiz/{} - Update quiz: title='{}', description='{}'", 
                quizId, request.getTitle(), request.getDescription());
        try {
            // Get current user ID from JWT token
            Long currentUserId = authUtil.getCurrentUserId(httpRequest);
            log.info("🔍 Updating quiz {} for user ID: {}", quizId, currentUserId);
            
            Optional<Quiz> quizOpt = quizRepository.findById(quizId);
            if (quizOpt.isEmpty()) {
                log.info("❌ Quiz not found for ID: {}", quizId);
                return ResponseEntity.notFound().build();
            }
            
            Quiz quiz = quizOpt.get();
            
            // Check if the current user owns this quiz
            if (!quiz.getOwnerId().equals(currentUserId)) {
                log.info("❌ RESPONSE: User {} is not authorized to update quiz {}", currentUserId, quizId);
                return ResponseEntity.status(403).body(new ApiError("You are not authorized to update this quiz"));
            }
            
            quiz.setTitle(request.getTitle());
            quiz.setDescription(request.getDescription());
            
            Quiz savedQuiz = quizRepository.save(quiz);
            log.info("💾 Quiz updated: {}", savedQuiz);
            
            // Log all quizzes in database after save
            List<Quiz> allQuizzes = quizRepository.findAll();
            log.info("📊 ALL QUIZZES IN DB AFTER UPDATE ({} total):", allQuizzes.size());
            for (Quiz q : allQuizzes) {
                log.info("  - {}", q);
            }
            
            return ResponseEntity.ok(savedQuiz);
        } catch (RuntimeException e) {
            log.error("❌ Authentication error updating quiz: {}", e.getMessage());
            return ResponseEntity.status(401).body(new ApiError("Authentication required: " + e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Error updating quiz: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new ApiError("Failed to update quiz: " + e.getMessage()));
        }
    }

    // QUESTION ENDPOINTS
    @Operation(summary = "Get all questions for a quiz", description = "Retrieve all questions for a specific quiz (only if owned by current user)")
    @GetMapping("/quiz/{quizId}/question")
    public ResponseEntity<?> getQuizQuestions(@PathVariable Long quizId, HttpServletRequest request) {
        log.info("📥 REQUEST: GET /api/quiz/{}/question - Get all questions for quiz", quizId);
        
        try {
            // Get current user ID from JWT token
            Long currentUserId = authUtil.getCurrentUserId(request);
            log.info("🔍 Getting questions for quiz {} for user ID: {}", quizId, currentUserId);
            
            // Check if quiz exists and is owned by current user
            if (!quizRepository.existsByIdAndOwnerId(quizId, currentUserId)) {
                log.info("❌ Quiz not found or not owned by user {} for ID: {}", currentUserId, quizId);
                return ResponseEntity.status(403).body(new ApiError("Quiz not found or you are not authorized to access it"));
            }
            
            List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrder(quizId);
            log.info("✅ RESPONSE: Found {} questions for quiz {}", questions.size(), quizId);
            return ResponseEntity.ok(questions);
            
        } catch (RuntimeException e) {
            log.error("❌ Authentication error getting quiz questions: {}", e.getMessage());
            return ResponseEntity.status(401).body(new ApiError("Authentication required: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get specific question", description = "Retrieve a specific question by quiz ID and question ID (only if quiz owned by current user)")
    @GetMapping("/quiz/{quizId}/question/{questionId}")
    public ResponseEntity<?> getQuestion(@PathVariable Long quizId, @PathVariable Long questionId, HttpServletRequest request) {
        log.info("📥 REQUEST: GET /api/quiz/{}/question/{} - Get specific question", quizId, questionId);
        
        try {
            // Get current user ID from JWT token
            Long currentUserId = authUtil.getCurrentUserId(request);
            log.info("🔍 Getting question {} from quiz {} for user ID: {}", questionId, quizId, currentUserId);
            
            // Check if quiz exists and is owned by current user
            if (!quizRepository.existsByIdAndOwnerId(quizId, currentUserId)) {
                log.info("❌ Quiz not found or not owned by user {} for ID: {}", currentUserId, quizId);
                return ResponseEntity.status(403).body(new ApiError("Quiz not found or you are not authorized to access it"));
            }
            
            Optional<QuizQuestion> question = questionRepository.findById(questionId);
            
            if (question.isEmpty() || !question.get().getQuizId().equals(quizId)) {
                log.info("❌ Question not found for quiz {} and question {}", quizId, questionId);
                return ResponseEntity.notFound().build();
            }
            
            log.info("✅ RESPONSE: Found question: {}", question.get());
            return ResponseEntity.ok(question.get());
            
        } catch (RuntimeException e) {
            log.error("❌ Authentication error getting question: {}", e.getMessage());
            return ResponseEntity.status(401).body(new ApiError("Authentication required: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Create or update question", description = "Create a new question or update existing one (only if quiz owned by current user)")
    @PostMapping("/quiz/{quizId}/question/{questionId}")
    public ResponseEntity<?> createOrUpdateQuestion(@PathVariable Long quizId, 
                                                   @PathVariable Long questionId,
                                                   @Valid @RequestBody CreateQuestionRequest request,
                                                   HttpServletRequest httpRequest) {
        log.info("🚀 createOrUpdateQuestion called with quizId={}, questionId={}, request={}", 
                quizId, questionId, request.getQuestion());
        try {
            // Get current user ID from JWT token
            Long currentUserId = authUtil.getCurrentUserId(httpRequest);
            log.info("🔍 Creating/updating question {} in quiz {} for user ID: {}", questionId, quizId, currentUserId);
            
            // Verify quiz exists and is owned by current user
            if (!quizRepository.existsByIdAndOwnerId(quizId, currentUserId)) {
                log.info("❌ Quiz not found or not owned by user {} for ID: {}", currentUserId, quizId);
                return ResponseEntity.status(403).body(new ApiError("Quiz not found or you are not authorized to modify it"));
            }
            QuizQuestion question;
            // Check if question exists
            Optional<QuizQuestion> existingQuestion = questionRepository.findById(questionId);
            
            if (existingQuestion.isPresent() && existingQuestion.get().getQuizId().equals(quizId)) {
                // Update existing question
                question = existingQuestion.get();
                question.setQuestionText(request.getQuestion());
                question.setOptions(request.getOptions());
                question.setCorrectAnswerIndex(request.getCorrectAnswer());
                question.setPoints(request.getPoints() != null ? request.getPoints() : 10);
                question.setTimeLimit(request.getTimeLimit() != null ? request.getTimeLimit() : 30);
            } else {
                // Create new question
                question = new QuizQuestion(quizId, request.getQuestion(), request.getOptions(), request.getCorrectAnswer());
                question.setId(questionId);
                question.setPoints(request.getPoints() != null ? request.getPoints() : 10);
                question.setTimeLimit(request.getTimeLimit() != null ? request.getTimeLimit() : 30);
                
                // Set question order
                Integer maxOrder = questionRepository.countByQuizId(quizId);
                question.setQuestionOrder(maxOrder != null ? maxOrder + 1 : 1);
            }
            
            QuizQuestion savedQuestion = questionRepository.save(question);
            log.info("💾 Question saved: {}", savedQuestion);
            
            // Log all questions in database after save
            List<QuizQuestion> allQuestions = questionRepository.findAll();
            log.info("📊 ALL QUESTIONS IN DB AFTER SAVE ({} total):", allQuestions.size());
            for (QuizQuestion q : allQuestions) {
                log.info("  - {}", q);
            }
            
            return ResponseEntity.ok(savedQuestion);
            
        } catch (RuntimeException e) {
            log.error("❌ Authentication error in createOrUpdateQuestion: {}", e.getMessage());
            return ResponseEntity.status(401).body(new ApiError("Authentication required: " + e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Error in createOrUpdateQuestion: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new ApiError("Failed to save question: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Create new question", description = "Create a new question for a quiz (only if quiz owned by current user)")
    @PostMapping("/quiz/{quizId}/question")
    public ResponseEntity<?> createQuestion(@PathVariable Long quizId, @Valid @RequestBody CreateQuestionRequest request, HttpServletRequest httpRequest) {
        log.info("🚀 createQuestion called with quizId={}, request={}", quizId, request.getQuestion());
        try {
            // Get current user ID from JWT token
            Long currentUserId = authUtil.getCurrentUserId(httpRequest);
            log.info("🔍 Creating question in quiz {} for user ID: {}", quizId, currentUserId);
            
            // Verify quiz exists and is owned by current user
            if (!quizRepository.existsByIdAndOwnerId(quizId, currentUserId)) {
                log.info("❌ Quiz not found or not owned by user {} for ID: {}", currentUserId, quizId);
                return ResponseEntity.status(403).body(new ApiError("Quiz not found or you are not authorized to modify it"));
            }
            
            QuizQuestion question = new QuizQuestion(quizId, request.getQuestion(), request.getOptions(), request.getCorrectAnswer());
            question.setPoints(request.getPoints() != null ? request.getPoints() : 10);
            question.setTimeLimit(request.getTimeLimit() != null ? request.getTimeLimit() : 30);
            
            // Set question order
            Integer maxOrder = questionRepository.countByQuizId(quizId);
            question.setQuestionOrder(maxOrder != null ? maxOrder + 1 : 1);
            
            QuizQuestion savedQuestion = questionRepository.save(question);
            log.info("💾 Question created: {}", savedQuestion);
            
            // Log all questions in database after save
            List<QuizQuestion> allQuestions = questionRepository.findAll();
            log.info("📊 ALL QUESTIONS IN DB AFTER CREATE ({} total):", allQuestions.size());
            for (QuizQuestion q : allQuestions) {
                log.info("  - {}", q);
            }
            
            return ResponseEntity.ok(savedQuestion);
            
        } catch (RuntimeException e) {
            log.error("❌ Authentication error in createQuestion: {}", e.getMessage());
            return ResponseEntity.status(401).body(new ApiError("Authentication required: " + e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Error in createQuestion: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(new ApiError("Failed to create question: " + e.getMessage()));
        }
    }

    // DTO Classes
    public static class CreateQuizRequest {
        private String title;
        private String description;

        public CreateQuizRequest() {}

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class CreateQuestionRequest {
        private String question;
        private List<String> options;
        private int correctAnswer;
        private Integer points;
        private Integer timeLimit;

        public CreateQuestionRequest() {}

        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }

        public List<String> getOptions() { return options; }
        public void setOptions(List<String> options) { this.options = options; }

        public int getCorrectAnswer() { return correctAnswer; }
        public void setCorrectAnswer(int correctAnswer) { this.correctAnswer = correctAnswer; }

        public Integer getPoints() { return points; }
        public void setPoints(Integer points) { this.points = points; }

        public Integer getTimeLimit() { return timeLimit; }
        public void setTimeLimit(Integer timeLimit) { this.timeLimit = timeLimit; }
    }

    public static class ApiError {
        private String message;

        public ApiError(String message) {
            this.message = message;
        }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
