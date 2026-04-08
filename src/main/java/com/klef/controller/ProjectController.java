package com.klef.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.klef.service.ProjectService;
import com.klef.model.Project;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.io.IOException;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService service;

    // GET ALL PROJECTS
    @GetMapping
    public List<Project> getAllProjects() {
        return service.getAllProjects();
    }

    // GET PROJECT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
        return service.getProjectById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET PROJECTS BY OWNER
    @GetMapping("/owner/{ownerId}")
    public List<Project> getProjectsByOwner(@PathVariable Long ownerId) {
        return service.getProjectsByOwnerId(ownerId);
    }

    // GET PUBLISHED PROJECTS (for Discover section)
    @GetMapping("/published")
    public List<Project> getPublishedProjects() {
        return service.getPublishedProjects();
    }

    // CREATE PROJECT
    @PostMapping
    public ResponseEntity<?> createProject(@RequestBody Project project, @RequestParam Long ownerId) {
        Project created = service.createProject(project, ownerId);
        if (created != null) {
            return ResponseEntity.ok(created);
        }
        return ResponseEntity.badRequest().body("Owner not found");
    }

    // UPDATE PROJECT
    @PutMapping("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id, @RequestBody Project project) {
        Project updated = service.updateProject(id, project);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE PROJECT
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
        service.deleteProject(id);
        return ResponseEntity.ok().build();
    }

    private final String UPLOAD_DIR = "uploads/";

    // UPLOAD DOCUMENT
    @PostMapping("/{id}/document")
    public ResponseEntity<?> uploadDocument(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String fileName = id + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            String documentURL = "/api/projects/" + id + "/document/download";
            
            Project p = service.getProjectById(id).orElse(null);
            if(p != null) {
                p.setDocumentName(file.getOriginalFilename());
                p.setDocumentURL(documentURL);
                service.updateProject(id, p);
            }

            return ResponseEntity.ok(p);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Could not upload the file: " + e.getMessage());
        }
    }

    // DOWNLOAD DOCUMENT
    @GetMapping("/{id}/document/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        try {
            Project p = service.getProjectById(id).orElse(null);
            if(p == null || p.getDocumentName() == null) {
                return ResponseEntity.notFound().build();
            }
            String fileName = id + "_" + p.getDocumentName();
            Path filePath = Paths.get(UPLOAD_DIR).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if(resource.exists()) {
                return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + p.getDocumentName() + "\"")
                    .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}
