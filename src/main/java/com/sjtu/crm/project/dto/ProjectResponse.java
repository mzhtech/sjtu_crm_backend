package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.ProjectDailyReport;
import com.sjtu.crm.project.domain.ProjectMember;
import com.sjtu.crm.project.domain.ProjectOutput;
import com.sjtu.crm.project.domain.ProjectStage;
import com.sjtu.crm.project.domain.ProjectStatus;
import com.sjtu.crm.project.domain.ProjectWeeklyReport;
import com.sjtu.crm.project.domain.ResearchProject;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProjectResponse {

    public Long id;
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
    public Integer progressPercent;
    public String tags;
    public String researchDirection;
    public String researchBackground;
    public String summary;
    public Integer memberCount;
    public Integer stageCount;
    public Integer outputCount;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    public List<MemberResponse> members;
    public List<StageResponse> stages;
    public List<OutputResponse> outputs;
    public List<DailyReportResponse> dailyReports;
    public List<WeeklyReportResponse> weeklyReports;

    public static ProjectResponse summaryFrom(ResearchProject project) {
        ProjectResponse response = basicFrom(project);
        response.memberCount = project.getMembers() == null ? 0 : project.getMembers().size();
        response.stageCount = project.getStages() == null ? 0 : project.getStages().size();
        response.outputCount = project.getOutputs() == null ? 0 : project.getOutputs().size();
        return response;
    }

    public static ProjectResponse detailFrom(ResearchProject project) {
        ProjectResponse response = summaryFrom(project);
        response.members = new ArrayList<MemberResponse>();
        for (ProjectMember member : project.getMembers()) {
            response.members.add(MemberResponse.from(member));
        }
        response.stages = new ArrayList<StageResponse>();
        for (ProjectStage stage : project.getStages()) {
            response.stages.add(StageResponse.from(stage));
        }
        response.outputs = new ArrayList<OutputResponse>();
        for (ProjectOutput output : project.getOutputs()) {
            response.outputs.add(OutputResponse.from(output));
        }
        response.dailyReports = new ArrayList<DailyReportResponse>();
        for (ProjectDailyReport report : project.getDailyReports()) {
            response.dailyReports.add(DailyReportResponse.from(report));
        }
        response.weeklyReports = new ArrayList<WeeklyReportResponse>();
        for (ProjectWeeklyReport report : project.getWeeklyReports()) {
            response.weeklyReports.add(WeeklyReportResponse.from(report));
        }
        return response;
    }

    private static ProjectResponse basicFrom(ResearchProject project) {
        ProjectResponse response = new ProjectResponse();
        response.id = project.getId();
        response.name = project.getName();
        response.projectCode = project.getProjectCode();
        response.status = project.getStatus();
        response.category = project.getCategory();
        response.level = project.getLevel();
        response.source = project.getSource();
        response.type = project.getType();
        response.demandUnit = project.getDemandUnit();
        response.demandContactName = project.getDemandContactName();
        response.demandContactPhone = project.getDemandContactPhone();
        response.executionDepartment = project.getExecutionDepartment();
        response.principalName = project.getPrincipalName();
        response.principalDepartment = project.getPrincipalDepartment();
        response.principalEmail = project.getPrincipalEmail();
        response.principalPhone = project.getPrincipalPhone();
        response.budgetAmount = project.getBudgetAmount();
        response.expectedPersonMonths = project.getExpectedPersonMonths();
        response.usedPersonMonths = project.getUsedPersonMonths();
        response.startDate = project.getStartDate();
        response.endDate = project.getEndDate();
        response.actualEndDate = project.getActualEndDate();
        response.progressPercent = project.getProgressPercent();
        response.tags = project.getTags();
        response.researchDirection = project.getResearchDirection();
        response.researchBackground = project.getResearchBackground();
        response.summary = project.getSummary();
        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        return response;
    }
}
