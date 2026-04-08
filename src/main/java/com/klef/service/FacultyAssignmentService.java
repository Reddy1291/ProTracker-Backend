package com.klef.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.klef.repository.FacultyAssignmentRepository;
import com.klef.repository.UserRepository;
import com.klef.model.FacultyAssignment;
import com.klef.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FacultyAssignmentService {

    @Autowired
    private FacultyAssignmentRepository assignmentRepo;

    @Autowired
    private UserRepository userRepo;

    // Student requests a faculty mentor
    public FacultyAssignment requestMentor(Long studentId, Long facultyId) {
        // Check if student already has an accepted mentor
        if (assignmentRepo.existsByStudent_IdAndStatus(studentId, "ACCEPTED")) {
            return null; // Already has a mentor
        }

        // Check if request already exists
        Optional<FacultyAssignment> existing = assignmentRepo.findByStudent_IdAndFaculty_Id(studentId, facultyId);
        if (existing.isPresent()) {
            return null; // Request already exists
        }

        Optional<User> student = userRepo.findById(studentId);
        Optional<User> faculty = userRepo.findById(facultyId);

        if (student.isPresent() && faculty.isPresent()) {
            FacultyAssignment assignment = new FacultyAssignment(student.get(), faculty.get());
            return assignmentRepo.save(assignment);
        }
        return null;
    }

    // Faculty accepts a request
    public FacultyAssignment acceptRequest(Long assignmentId) {
        return assignmentRepo.findById(assignmentId).map(assignment -> {
            assignment.setStatus("ACCEPTED");
            assignment.setRespondedAt(LocalDateTime.now());
            return assignmentRepo.save(assignment);
        }).orElse(null);
    }

    // Faculty rejects a request
    public FacultyAssignment rejectRequest(Long assignmentId) {
        return assignmentRepo.findById(assignmentId).map(assignment -> {
            assignment.setStatus("REJECTED");
            assignment.setRespondedAt(LocalDateTime.now());
            return assignmentRepo.save(assignment);
        }).orElse(null);
    }

    // Get all assignments for a student
    public List<FacultyAssignment> getByStudent(Long studentId) {
        return assignmentRepo.findByStudent_Id(studentId);
    }

    // Get all assignments for a faculty
    public List<FacultyAssignment> getByFaculty(Long facultyId) {
        return assignmentRepo.findByFaculty_Id(facultyId);
    }

    // Get pending requests for a faculty
    public List<FacultyAssignment> getPendingForFaculty(Long facultyId) {
        return assignmentRepo.findByFaculty_IdAndStatus(facultyId, "PENDING");
    }

    // Get accepted mentees for a faculty
    public List<FacultyAssignment> getAcceptedForFaculty(Long facultyId) {
        return assignmentRepo.findByFaculty_IdAndStatus(facultyId, "ACCEPTED");
    }

    // Get the accepted mentor for a student
    public FacultyAssignment getAcceptedMentor(Long studentId) {
        List<FacultyAssignment> accepted = assignmentRepo.findByStudent_IdAndStatus(studentId, "ACCEPTED");
        return accepted.isEmpty() ? null : accepted.get(0);
    }

    // Check if faculty is assigned to a student (accepted)
    public boolean isFacultyAssignedToStudent(Long facultyId, Long studentId) {
        return assignmentRepo.existsByStudent_IdAndFaculty_IdAndStatus(studentId, facultyId, "ACCEPTED");
    }

    // Get all faculty users (filtered by department optionally)
    public List<User> getAllFaculty() {
        List<User> allUsers = userRepo.findAll();
        return allUsers.stream().filter(u -> "faculty".equals(u.getRole())).toList();
    }

    // Delete assignment
    public void deleteAssignment(Long id) {
        assignmentRepo.deleteById(id);
    }
}
