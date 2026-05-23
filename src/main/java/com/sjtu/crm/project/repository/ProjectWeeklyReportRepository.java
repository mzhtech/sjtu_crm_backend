package com.sjtu.crm.project.repository;

import com.sjtu.crm.project.domain.ProjectWeeklyReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectWeeklyReportRepository extends JpaRepository<ProjectWeeklyReport, Long> {

    List<ProjectWeeklyReport> findByProjectIdOrderByWeekStartDescIdDesc(Long projectId);

    Optional<ProjectWeeklyReport> findByIdAndProjectId(Long id, Long projectId);
}
