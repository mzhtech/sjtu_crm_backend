package com.sjtu.crm.project.repository;

import com.sjtu.crm.project.domain.ProjectStatus;
import com.sjtu.crm.project.domain.ResearchProject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResearchProjectRepository extends JpaRepository<ResearchProject, Long> {

    @Query("select p from ResearchProject p " +
            "where (:keyword is null or :keyword = '' " +
            "or lower(p.name) like lower(concat('%', :keyword, '%')) " +
            "or lower(p.projectCode) like lower(concat('%', :keyword, '%')) " +
            "or lower(p.principalName) like lower(concat('%', :keyword, '%')) " +
            "or lower(p.demandUnit) like lower(concat('%', :keyword, '%'))) " +
            "and (:status is null or p.status = :status)")
    Page<ResearchProject> search(@Param("keyword") String keyword,
                                 @Param("status") ProjectStatus status,
                                 Pageable pageable);

    boolean existsByProjectCode(String projectCode);

    boolean existsByProjectCodeAndIdNot(String projectCode, Long id);
}
