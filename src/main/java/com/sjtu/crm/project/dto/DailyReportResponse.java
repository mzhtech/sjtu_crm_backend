package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.ProjectDailyReport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DailyReportResponse {

    public Long id;
    public LocalDate reportDate;
    public String createdBy;
    public BigDecimal workHours;
    public String content;
    public String risk;
    public String nextPlan;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;

    public static DailyReportResponse from(ProjectDailyReport report) {
        DailyReportResponse response = new DailyReportResponse();
        response.id = report.getId();
        response.reportDate = report.getReportDate();
        response.createdBy = report.getCreatedBy();
        response.workHours = report.getWorkHours();
        response.content = report.getContent();
        response.risk = report.getRisk();
        response.nextPlan = report.getNextPlan();
        response.createdAt = report.getCreatedAt();
        response.updatedAt = report.getUpdatedAt();
        return response;
    }
}
