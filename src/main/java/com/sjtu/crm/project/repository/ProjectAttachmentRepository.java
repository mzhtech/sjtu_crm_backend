package com.sjtu.crm.project.repository;

import com.sjtu.crm.project.domain.AttachmentCategory;
import com.sjtu.crm.project.domain.ProjectAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectAttachmentRepository extends JpaRepository<ProjectAttachment, Long> {

    List<ProjectAttachment> findByProjectIdOrderByCreatedAtDescIdDesc(Long projectId);

    List<ProjectAttachment> findByProjectIdAndCategoryOrderByCreatedAtDescIdDesc(Long projectId, AttachmentCategory category);

    List<ProjectAttachment> findByProjectId(Long projectId);

    Optional<ProjectAttachment> findByIdAndProjectId(Long id, Long projectId);
}
