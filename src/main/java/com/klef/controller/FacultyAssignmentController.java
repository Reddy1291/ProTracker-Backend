package com.klef.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.klef.service.FacultyAssignmentService;
import com.klef.model.FacultyAssignment;
import com.klef.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
public class FacultyAssignmentController {

    @Autowired
    private FacultyAssignmentService service;

    // Student requests a faculty mentor
    @PostMapping("/request")
    public ResponseEntity<?> requestMentor(@RequestParam Long studentId, @RequestParam Long facultyId) {
        Map<String, Object> response = new HashMap<>();
        FacultyAssignment assignment = service.requestMentor(studentId, facultyId);
        if (assignment != null) {
            response.put("success", true);
            response.put("assignment", assignment);
            response.put("message", "Mentor request sent successfully!");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "Request failed. You may already have a mentor or a pending request to this faculty.");
        return ResponseEntity.status(409).body(response);
    }

    // Faculty accepts a request
    @PutMapping("/{id}/accept")
    public ResponseEntity<?> acceptRequest(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        FacultyAssignment assignment = service.acceptRequest(id);
        if (assignment != null) {
            response.put("success", true);
            response.put("assignment", assignment);
            response.put("message", "Request accepted!");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "Assignment not found.");
        return ResponseEntity.notFound().build();
    }

    // Faculty rejects a request
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        FacultyAssignment assignment = service.rejectRequest(id);
        if (assignment != null) {
            response.put("success", true);
            response.put("assignment", assignment);
            response.put("message", "Request rejected.");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "Assignment not found.");
        return ResponseEntity.notFound().build();
    }

    // Get all assignments for a student
    @GetMapping("/student/{studentId}")
    public List<FacultyAssignment> getByStudent(@PathVariable Long studentId) {
        return service.getByStudent(studentId);
    }

    // Get all assignments for a faculty
    @GetMapping("/faculty/{facultyId}")
    public List<FacultyAssignment> getByFaculty(@PathVariable Long facultyId) {
        return service.getByFaculty(facultyId);
    }

    // Get pending requests for a faculty
    @GetMapping("/faculty/{facultyId}/pending")
    public List<FacultyAssignment> getPendingForFaculty(@PathVariable Long facultyId) {
        return service.getPendingForFaculty(facultyId);
    }

    // Get accepted mentees for a faculty
    @GetMapping("/faculty/{facultyId}/accepted")
    public List<FacultyAssignment> getAcceptedForFaculty(@PathVariable Long facultyId) {
        return service.getAcceptedForFaculty(facultyId);
    }

    // Get the accepted mentor for a student
    @GetMapping("/student/{studentId}/mentor")
    public ResponseEntity<?> getAcceptedMentor(@PathVariable Long studentId) {
        FacultyAssignment mentor = service.getAcceptedMentor(studentId);
        if (mentor != null) {
            return ResponseEntity.ok(mentor);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("message", "No assigned mentor yet.");
        return ResponseEntity.ok(response);
    }

    // Check if faculty is assigned to student
    @GetMapping("/check")
    public ResponseEntity<?> checkAssignment(@RequestParam Long facultyId, @RequestParam Long studentId) {
        Map<String, Object> response = new HashMap<>();
        boolean assigned = service.isFacultyAssignedToStudent(facultyId, studentId);
        response.put("assigned", assigned);
        return ResponseEntity.ok(response);
    }

    // Get all faculty users (for student to browse)
    @GetMapping("/faculty-list")
    public List<User> getAllFaculty() {
        return service.getAllFaculty();
    }

    // Delete assignment
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAssignment(@PathVariable Long id) {
        service.deleteAssignment(id);
        return ResponseEntity.ok().build();
    }
}
