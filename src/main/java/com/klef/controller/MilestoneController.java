package com.klef.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.klef.service.MilestoneService;
import com.klef.model.Milestone;

import java.util.List;

@RestController
@RequestMapping("/api/milestones")
public class MilestoneController {

    @Autowired
    private MilestoneService service;

    // GET MILESTONES BY PROJECT ID
    @GetMapping("/project/{projectId}")
    public List<Milestone> getMilestonesByProject(@PathVariable Long projectId) {
        return service.getMilestonesByProjectId(projectId);
    }

    // GET MILESTONE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Milestone> getMilestoneById(@PathVariable Long id) {
        return service.getMilestoneById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CREATE MILESTONE
    @PostMapping
    public ResponseEntity<?> createMilestone(@RequestBody Milestone milestone, @RequestParam Long projectId) {
        Milestone created = service.createMilestone(milestone, projectId);
        if (created != null) {
            return ResponseEntity.ok(created);
        }
        return ResponseEntity.badRequest().body("Project not found");
    }

    // UPDATE MILESTONE
    @PutMapping("/{id}")
    public ResponseEntity<Milestone> updateMilestone(@PathVariable Long id, @RequestBody Milestone milestone) {
        Milestone updated = service.updateMilestone(id, milestone);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE MILESTONE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMilestone(@PathVariable Long id) {
        service.deleteMilestone(id);
        return ResponseEntity.ok().build();
    }
}
