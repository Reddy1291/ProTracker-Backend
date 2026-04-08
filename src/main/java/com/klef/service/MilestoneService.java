package com.klef.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.klef.repository.MilestoneRepository;
import com.klef.repository.ProjectRepository;
import com.klef.model.Milestone;
import com.klef.model.Project;

import java.util.List;
import java.util.Optional;

@Service
public class MilestoneService {

    @Autowired
    private MilestoneRepository milestoneRepo;

    @Autowired
    private ProjectRepository projectRepo;

    public List<Milestone> getMilestonesByProjectId(Long projectId) {
        return milestoneRepo.findByProject_Id(projectId);
    }

    public Optional<Milestone> getMilestoneById(Long id) {
        return milestoneRepo.findById(id);
    }

    public Milestone createMilestone(Milestone milestone, Long projectId) {
        Optional<Project> project = projectRepo.findById(projectId);
        if (project.isPresent()) {
            milestone.setProject(project.get());
            return milestoneRepo.save(milestone);
        }
        return null;
    }

    public Milestone updateMilestone(Long id, Milestone updated) {
        return milestoneRepo.findById(id).map(milestone -> {
            if (updated.getTitle() != null) milestone.setTitle(updated.getTitle());
            if (updated.getDescription() != null) milestone.setDescription(updated.getDescription());
            if (updated.getDueDate() != null) milestone.setDueDate(updated.getDueDate());
            if (updated.getStatus() != null) milestone.setStatus(updated.getStatus());
            if (updated.getPercentComplete() != null) milestone.setPercentComplete(updated.getPercentComplete());
            return milestoneRepo.save(milestone);
        }).orElse(null);
    }

    public void deleteMilestone(Long id) {
        milestoneRepo.deleteById(id);
    }
}
