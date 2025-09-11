package org.kahoot.builder.services;

import org.kahoot.builder.entity.Quiz;
import org.kahoot.builder.entity.QuizQuestion;
import org.kahoot.builder.entity.User;
import org.kahoot.builder.repository.QuizQuestionRepository;
import org.kahoot.builder.repository.QuizRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizService {

    @Autowired
    private QuizQuestionRepository questionRepository;

    @Autowired
    private QuizRepository quizRepository;

    public List<Quiz> getOwnerQuizzes(String owner) {
        User user = new User();
        user.setId(Long.parseLong(owner));
        List<Quiz> quizzes = quizRepository.findByCreator(user);

        // Populate questions for each quiz
        for (Quiz quiz : quizzes) {
            List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrder(quiz.getId());
            quiz.setQuestions(questions);
        }
        return quizzes;
    }

    @Bean
    public HealthIndicator getHealthIndicator(QuizRepository repo){
        return ()->{
            if (repo.count()>0) {
                return Health.up().withDetail("quiz db", "Operational").build();
            } else {
                return Health.down().withDetail("externalService", "Down").build();
            }
        };
    }
}