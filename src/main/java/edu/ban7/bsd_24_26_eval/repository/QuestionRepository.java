package edu.ban7.bsd_24_26_eval.repository;

import edu.ban7.bsd_24_26_eval.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Integer> {
    List<Question> findBySessionId(Integer sessionId);
}
