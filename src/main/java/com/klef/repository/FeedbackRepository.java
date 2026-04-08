package com.klef.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klef.model.Feedback;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByProject_Id(Long projectId);
    List<Feedback> findByAuthorId(Long authorId);
}
