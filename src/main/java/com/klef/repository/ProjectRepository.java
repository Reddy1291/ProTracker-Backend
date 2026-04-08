package com.klef.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klef.model.Project;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwner_Id(Long ownerId);
    List<Project> findByPublishedTrue();
    List<Project> findByVisibility(String visibility);
}
