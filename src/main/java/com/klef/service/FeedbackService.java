package com.klef.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.klef.repository.FeedbackRepository;
import com.klef.repository.ProjectRepository;
import com.klef.model.Feedback;
import com.klef.model.Project;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepo;

    @Autowired
    private ProjectRepository projectRepo;

    public List<Feedback> getFeedbackByProjectId(Long projectId) {
        return feedbackRepo.findByProject_Id(projectId);
    }

    public List<Feedback> getFeedbackByAuthorId(Long authorId) {
        return feedbackRepo.findByAuthorId(authorId);
    }

    public Feedback createFeedback(Feedback feedback, Long projectId) {
        Optional<Project> project = projectRepo.findById(projectId);
        if (project.isPresent()) {
            feedback.setProject(project.get());
            return feedbackRepo.save(feedback);
        }
        return null;
    }

    public Feedback updateFeedback(Long id, Feedback updated) {
        return feedbackRepo.findById(id).map(feedback -> {
            if (updated.getContent() != null) feedback.setContent(updated.getContent());
            if (updated.getStatus() != null) feedback.setStatus(updated.getStatus());
            if (updated.getRating() != null) feedback.setRating(updated.getRating());
            return feedbackRepo.save(feedback);
        }).orElse(null);
    }

    public void deleteFeedback(Long id) {
        feedbackRepo.deleteById(id);
    }
}
