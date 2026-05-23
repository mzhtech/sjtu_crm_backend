package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.OutputStatus;
import com.sjtu.crm.project.domain.OutputType;
import com.sjtu.crm.project.domain.ProjectOutput;

import java.time.LocalDate;

public class OutputResponse {

    public Long id;
    public OutputType type;
    public OutputStatus status;
    public String title;
    public String ownerName;
    public LocalDate plannedDate;
    public LocalDate completedDate;
    public String description;

    public static OutputResponse from(ProjectOutput output) {
        OutputResponse response = new OutputResponse();
        response.id = output.getId();
        response.type = output.getType();
        response.status = output.getStatus();
        response.title = output.getTitle();
        response.ownerName = output.getOwnerName();
        response.plannedDate = output.getPlannedDate();
        response.completedDate = output.getCompletedDate();
        response.description = output.getDescription();
        return response;
    }
}
