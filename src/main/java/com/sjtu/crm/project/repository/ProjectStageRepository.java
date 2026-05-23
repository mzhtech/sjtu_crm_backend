package com.sjtu.crm.project.repository;

import com.sjtu.crm.project.domain.ProjectStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectStageRepository extends JpaRepository<ProjectStage, Long> {

    List<ProjectStage> findByProjectIdOrderBySortOrderAscPlannedDateAscIdAsc(Long projectId);

    Optional<ProjectStage> findByIdAndProjectId(Long id, Long projectId);
}
