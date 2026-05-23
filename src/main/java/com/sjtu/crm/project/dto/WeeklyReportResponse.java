package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.ProjectWeeklyReport;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class WeeklyReportResponse {

    public Long id;
    public LocalDate weekStart;
    public LocalDate weekEnd;
    public String createdBy;
    public Integer completionPercent;
    public String summary;
    public String risk;
    public String nextWeekPlan;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;

    public static WeeklyReportResponse from(ProjectWeeklyReport report) {
        WeeklyReportResponse response = new WeeklyReportResponse();
        response.id = report.getId();
        response.weekStart = report.getWeekStart();
        response.weekEnd = report.getWeekEnd();
        response.createdBy = report.getCreatedBy();
        response.completionPercent = report.getCompletionPercent();
        response.summary = report.getSummary();
        response.risk = report.getRisk();
        response.nextWeekPlan = report.getNextWeekPlan();
        response.createdAt = report.getCreatedAt();
        response.updatedAt = report.getUpdatedAt();
        return response;
    }
}
