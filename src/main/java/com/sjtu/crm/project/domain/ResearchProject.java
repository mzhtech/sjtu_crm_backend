package com.sjtu.crm.project.domain;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Index;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "research_projects",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_research_project_code", columnNames = "project_code")
        },
        indexes = {
                @Index(name = "idx_research_project_name", columnList = "name"),
                @Index(name = "idx_research_project_status", columnList = "status")
        }
)
public class ResearchProject extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "project_code", length = 80)
    private String projectCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ProjectStatus status = ProjectStatus.DEMAND_SUBMITTED;

    @Column(length = 80)
    private String category;

    @Column(length = 80)
    private String level;

    @Column(length = 120)
    private String source;

    @Column(length = 80)
    private String type;

    @Column(length = 120)
    private String demandUnit;

    @Column(length = 100)
    private String demandContactName;

    @Column(length = 40)
    private String demandContactPhone;

    @Column(length = 120)
    private String executionDepartment;

    @Column(length = 100)
    private String principalName;

    @Column(length = 120)
    private String principalDepartment;

    @Column(length = 120)
    private String principalEmail;

    @Column(length = 40)
    private String principalPhone;

    @Column(precision = 14, scale = 2)
    private BigDecimal budgetAmount;

    @Column(precision = 8, scale = 2)
    private BigDecimal expectedPersonMonths;

    @Column(precision = 8, scale = 2)
    private BigDecimal usedPersonMonths;

    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDate actualEndDate;

    private Integer progressPercent = 0;

    @Column(length = 500)
    private String tags;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String researchDirection;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String researchBackground;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String summary;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ProjectMember> members = new ArrayList<ProjectMember>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC, plannedDate ASC, id ASC")
    private List<ProjectStage> stages = new ArrayList<ProjectStage>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("plannedDate ASC, id ASC")
    private List<ProjectOutput> outputs = new ArrayList<ProjectOutput>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("reportDate DESC, id DESC")
    private List<ProjectDailyReport> dailyReports = new ArrayList<ProjectDailyReport>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("weekStart DESC, id DESC")
    private List<ProjectWeeklyReport> weeklyReports = new ArrayList<ProjectWeeklyReport>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDemandUnit() {
        return demandUnit;
    }

    public void setDemandUnit(String demandUnit) {
        this.demandUnit = demandUnit;
    }

    public String getDemandContactName() {
        return demandContactName;
    }

    public void setDemandContactName(String demandContactName) {
        this.demandContactName = demandContactName;
    }

    public String getDemandContactPhone() {
        return demandContactPhone;
    }

    public void setDemandContactPhone(String demandContactPhone) {
        this.demandContactPhone = demandContactPhone;
    }

    public String getExecutionDepartment() {
        return executionDepartment;
    }

    public void setExecutionDepartment(String executionDepartment) {
        this.executionDepartment = executionDepartment;
    }

    public String getPrincipalName() {
        return principalName;
    }

    public void setPrincipalName(String principalName) {
        this.principalName = principalName;
    }

    public String getPrincipalDepartment() {
        return principalDepartment;
    }

    public void setPrincipalDepartment(String principalDepartment) {
        this.principalDepartment = principalDepartment;
    }

    public String getPrincipalEmail() {
        return principalEmail;
    }

    public void setPrincipalEmail(String principalEmail) {
        this.principalEmail = principalEmail;
    }

    public String getPrincipalPhone() {
        return principalPhone;
    }

    public void setPrincipalPhone(String principalPhone) {
        this.principalPhone = principalPhone;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    public BigDecimal getExpectedPersonMonths() {
        return expectedPersonMonths;
    }

    public void setExpectedPersonMonths(BigDecimal expectedPersonMonths) {
        this.expectedPersonMonths = expectedPersonMonths;
    }

    public BigDecimal getUsedPersonMonths() {
        return usedPersonMonths;
    }

    public void setUsedPersonMonths(BigDecimal usedPersonMonths) {
        this.usedPersonMonths = usedPersonMonths;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getActualEndDate() {
        return actualEndDate;
    }

    public void setActualEndDate(LocalDate actualEndDate) {
        this.actualEndDate = actualEndDate;
    }

    public Integer getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(Integer progressPercent) {
        this.progressPercent = progressPercent;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getResearchDirection() {
        return researchDirection;
    }

    public void setResearchDirection(String researchDirection) {
        this.researchDirection = researchDirection;
    }

    public String getResearchBackground() {
        return researchBackground;
    }

    public void setResearchBackground(String researchBackground) {
        this.researchBackground = researchBackground;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<ProjectMember> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMember> members) {
        this.members = members;
    }

    public List<ProjectStage> getStages() {
        return stages;
    }

    public void setStages(List<ProjectStage> stages) {
        this.stages = stages;
    }

    public List<ProjectOutput> getOutputs() {
        return outputs;
    }

    public void setOutputs(List<ProjectOutput> outputs) {
        this.outputs = outputs;
    }

    public List<ProjectDailyReport> getDailyReports() {
        return dailyReports;
    }

    public void setDailyReports(List<ProjectDailyReport> dailyReports) {
        this.dailyReports = dailyReports;
    }

    public List<ProjectWeeklyReport> getWeeklyReports() {
        return weeklyReports;
    }

    public void setWeeklyReports(List<ProjectWeeklyReport> weeklyReports) {
        this.weeklyReports = weeklyReports;
    }
}
