package com.klef.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klef.model.FacultyAssignment;
import java.util.List;
import java.util.Optional;

public interface FacultyAssignmentRepository extends JpaRepository<FacultyAssignment, Long> {
    List<FacultyAssignment> findByStudent_Id(Long studentId);
    List<FacultyAssignment> findByFaculty_Id(Long facultyId);
    List<FacultyAssignment> findByStudent_IdAndStatus(Long studentId, String status);
    List<FacultyAssignment> findByFaculty_IdAndStatus(Long facultyId, String status);
    Optional<FacultyAssignment> findByStudent_IdAndFaculty_Id(Long studentId, Long facultyId);
    boolean existsByStudent_IdAndFaculty_IdAndStatus(Long studentId, Long facultyId, String status);
    boolean existsByStudent_IdAndStatus(Long studentId, String status);
}
