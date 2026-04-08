package com.klef.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.klef.service.FeedbackService;
import com.klef.service.FacultyAssignmentService;
import com.klef.model.Feedback;
import com.klef.model.Project;
import com.klef.repository.ProjectRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService service;

    @Autowired
    private FacultyAssignmentService assignmentService;

    @Autowired
    private ProjectRepository projectRepo;

    // GET FEEDBACK BY PROJECT ID
    @GetMapping("/project/{projectId}")
    public List<Feedback> getFeedbackByProject(@PathVariable Long projectId) {
        return service.getFeedbackByProjectId(projectId);
    }

    // GET FEEDBACK BY AUTHOR
    @GetMapping("/author/{authorId}")
    public List<Feedback> getFeedbackByAuthor(@PathVariable Long authorId) {
        return service.getFeedbackByAuthorId(authorId);
    }

    // CREATE FEEDBACK (with faculty assignment check)
    @PostMapping
    public ResponseEntity<?> createFeedback(@RequestBody Feedback feedback, @RequestParam Long projectId) {
        Map<String, Object> response = new HashMap<>();

        // Get the project to find the owner (student)
        Optional<Project> projectOpt = projectRepo.findById(projectId);
        if (projectOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Project not found");
            return ResponseEntity.badRequest().body(response);
        }

        Project project = projectOpt.get();
        Long studentId = project.getOwnerId();
        Long facultyId = feedback.getAuthorId();

        // Check if the faculty is assigned to this student
        if (facultyId != null && !assignmentService.isFacultyAssignedToStudent(facultyId, studentId)) {
            response.put("success", false);
            response.put("message", "You are not assigned as a mentor to this student. Only assigned faculty can give feedback.");
            return ResponseEntity.status(403).body(response);
        }

        Feedback created = service.createFeedback(feedback, projectId);
        if (created != null) {
            return ResponseEntity.ok(created);
        }
        response.put("success", false);
        response.put("message", "Failed to create feedback");
        return ResponseEntity.badRequest().body(response);
    }

    // UPDATE FEEDBACK
    @PutMapping("/{id}")
    public ResponseEntity<Feedback> updateFeedback(@PathVariable Long id, @RequestBody Feedback feedback) {
        Feedback updated = service.updateFeedback(id, feedback);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE FEEDBACK
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable Long id) {
        service.deleteFeedback(id);
        return ResponseEntity.ok().build();
    }
}
