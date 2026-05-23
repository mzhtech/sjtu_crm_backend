package com.sjtu.crm.project.repository;

import com.sjtu.crm.project.domain.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    List<ProjectMember> findByProjectIdOrderByIdAsc(Long projectId);

    Optional<ProjectMember> findByIdAndProjectId(Long id, Long projectId);
}
