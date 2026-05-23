package com.sjtu.crm.project.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

public class WeeklyReportRequest {

    @NotNull
    public LocalDate weekStart;

    @NotNull
    public LocalDate weekEnd;

    public String createdBy;

    @Min(0)
    @Max(100)
    public Integer completionPercent;

    public String summary;
    public String risk;
    public String nextWeekPlan;
}
