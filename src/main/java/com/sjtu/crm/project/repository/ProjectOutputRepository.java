package com.sjtu.crm.project.repository;

import com.sjtu.crm.project.domain.ProjectOutput;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectOutputRepository extends JpaRepository<ProjectOutput, Long> {

    List<ProjectOutput> findByProjectIdOrderByPlannedDateAscIdAsc(Long projectId);

    Optional<ProjectOutput> findByIdAndProjectId(Long id, Long projectId);
}
