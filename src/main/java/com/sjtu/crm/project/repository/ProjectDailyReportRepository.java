package com.sjtu.crm.project.repository;

import com.sjtu.crm.project.domain.ProjectDailyReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectDailyReportRepository extends JpaRepository<ProjectDailyReport, Long> {

    List<ProjectDailyReport> findByProjectIdOrderByReportDateDescIdDesc(Long projectId);

    Optional<ProjectDailyReport> findByIdAndProjectId(Long id, Long projectId);
}
