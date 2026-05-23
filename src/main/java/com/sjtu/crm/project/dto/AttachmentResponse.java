package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.AttachmentCategory;
import com.sjtu.crm.project.domain.ProjectAttachment;

import java.time.LocalDateTime;

public class AttachmentResponse {

    public Long id;
    public AttachmentCategory category;
    public String relatedType;
    public Long relatedId;
    public String originalName;
    public String contentType;
    public Long sizeBytes;
    public String downloadUrl;
    public LocalDateTime createdAt;

    public static AttachmentResponse from(ProjectAttachment attachment) {
        AttachmentResponse response = new AttachmentResponse();
        response.id = attachment.getId();
        response.category = attachment.getCategory();
        response.relatedType = attachment.getRelatedType();
        response.relatedId = attachment.getRelatedId();
        response.originalName = attachment.getOriginalName();
        response.contentType = attachment.getContentType();
        response.sizeBytes = attachment.getSizeBytes();
        response.downloadUrl = "/api/projects/" + attachment.getProject().getId()
                + "/attachments/" + attachment.getId() + "/download";
        response.createdAt = attachment.getCreatedAt();
        return response;
    }
}
