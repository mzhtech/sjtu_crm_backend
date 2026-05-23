package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.StageStatus;
import com.sjtu.crm.project.domain.StageType;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

public class StageRequest {

    @NotBlank
    public String name;

    public StageType type;
    public StageStatus status;
    public LocalDate plannedDate;
    public LocalDate completedDate;
    public Integer sortOrder;
    public String remark;
}
