package com.klef.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "faculty_assignments")
public class FacultyAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "faculty_id", nullable = false)
    private User faculty;

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, ACCEPTED, REJECTED

    private LocalDateTime requestedAt;
    private LocalDateTime respondedAt;

    @PrePersist
    protected void onCreate() {
        requestedAt = LocalDateTime.now();
    }

    // Constructors
    public FacultyAssignment() {}

    public FacultyAssignment(User student, User faculty) {
        this.student = student;
        this.faculty = faculty;
        this.status = "PENDING";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public User getFaculty() { return faculty; }
    public void setFaculty(User faculty) { this.faculty = faculty; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }

    public LocalDateTime getRespondedAt() { return respondedAt; }
    public void setRespondedAt(LocalDateTime respondedAt) { this.respondedAt = respondedAt; }

    // Helper getters for API responses
    public Long getStudentId() { return student != null ? student.getId() : null; }
    public Long getFacultyId() { return faculty != null ? faculty.getId() : null; }
    public String getStudentName() { return student != null ? student.getName() : null; }
    public String getFacultyName() { return faculty != null ? faculty.getName() : null; }
    public String getStudentEmail() { return student != null ? student.getEmail() : null; }
    public String getFacultyEmail() { return faculty != null ? faculty.getEmail() : null; }
    public String getStudentDepartment() { return student != null ? student.getDepartment() : null; }
    public String getStudentYear() { return student != null ? student.getYear() : null; }
    public String getFacultyDepartment() { return faculty != null ? faculty.getDepartment() : null; }
    public String getStudentAvatarURL() { return student != null ? student.getAvatarURL() : null; }
    public String getFacultyAvatarURL() { return faculty != null ? faculty.getAvatarURL() : null; }
}
