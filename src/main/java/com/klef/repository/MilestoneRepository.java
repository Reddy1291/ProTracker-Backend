package com.klef.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klef.model.Milestone;
import java.util.List;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    List<Milestone> findByProject_Id(Long projectId);
}
