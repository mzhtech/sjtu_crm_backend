package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.ProjectStage;
import com.sjtu.crm.project.domain.StageStatus;
import com.sjtu.crm.project.domain.StageType;

import java.time.LocalDate;

public class StageResponse {

    public Long id;
    public String name;
    public StageType type;
    public StageStatus status;
    public LocalDate plannedDate;
    public LocalDate completedDate;
    public Integer sortOrder;
    public String remark;

    public static StageResponse from(ProjectStage stage) {
        StageResponse response = new StageResponse();
        response.id = stage.getId();
        response.name = stage.getName();
        response.type = stage.getType();
        response.status = stage.getStatus();
        response.plannedDate = stage.getPlannedDate();
        response.completedDate = stage.getCompletedDate();
        response.sortOrder = stage.getSortOrder();
        response.remark = stage.getRemark();
        return response;
    }
}
