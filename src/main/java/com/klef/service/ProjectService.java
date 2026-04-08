package com.klef.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.klef.repository.ProjectRepository;
import com.klef.repository.UserRepository;
import com.klef.model.Project;
import com.klef.model.User;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepo;

    @Autowired
    private UserRepository userRepo;

    public List<Project> getAllProjects() {
        return projectRepo.findAll();
    }

    public Optional<Project> getProjectById(Long id) {
        return projectRepo.findById(id);
    }

    public List<Project> getProjectsByOwnerId(Long ownerId) {
        return projectRepo.findByOwner_Id(ownerId);
    }

    public List<Project> getPublishedProjects() {
        return projectRepo.findByPublishedTrue();
    }

    public Project createProject(Project project, Long ownerId) {
        Optional<User> owner = userRepo.findById(ownerId);
        if (owner.isPresent()) {
            project.setOwner(owner.get());
            return projectRepo.save(project);
        }
        return null;
    }

    public Project updateProject(Long id, Project updatedProject) {
        return projectRepo.findById(id).map(project -> {
            if (updatedProject.getTitle() != null) project.setTitle(updatedProject.getTitle());
            if (updatedProject.getAbstractText() != null) project.setAbstractText(updatedProject.getAbstractText());
            if (updatedProject.getTags() != null) project.setTags(updatedProject.getTags());
            if (updatedProject.getCoverImageURL() != null) project.setCoverImageURL(updatedProject.getCoverImageURL());
            if (updatedProject.getMedia() != null) project.setMedia(updatedProject.getMedia());
            if (updatedProject.getRepoLink() != null) project.setRepoLink(updatedProject.getRepoLink());
            if (updatedProject.getDemoLink() != null) project.setDemoLink(updatedProject.getDemoLink());
            if (updatedProject.getPublished() != null) project.setPublished(updatedProject.getPublished());
            if (updatedProject.getVisibility() != null) project.setVisibility(updatedProject.getVisibility());
            if (updatedProject.getProgress() != null) project.setProgress(updatedProject.getProgress());
            if (updatedProject.getTechStack() != null) project.setTechStack(updatedProject.getTechStack());
            if (updatedProject.getFeatures() != null) project.setFeatures(updatedProject.getFeatures());
            return projectRepo.save(project);
        }).orElse(null);
    }

    public void deleteProject(Long id) {
        projectRepo.deleteById(id);
    }
}
