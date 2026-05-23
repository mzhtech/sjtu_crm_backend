package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.ProjectStatus;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ProjectRequest {

    @NotBlank
    public String name;

    public String projectCode;
    public ProjectStatus status;
    public String category;
    public String level;
    public String source;
    public String type;
    public String demandUnit;
    public String demandContactName;
    public String demandContactPhone;
    public String executionDepartment;
    public String principalName;
    public String principalDepartment;
    public String principalEmail;
    public String principalPhone;
    public BigDecimal budgetAmount;
    public BigDecimal expectedPersonMonths;
    public BigDecimal usedPersonMonths;
    public LocalDate startDate;
    public LocalDate endDate;
    public LocalDate actualEndDate;

    @Min(0)
    @Max(100)
    public Integer progressPercent;

    public String tags;
    public String researchDirection;
    public String researchBackground;
    public String summary;
}
