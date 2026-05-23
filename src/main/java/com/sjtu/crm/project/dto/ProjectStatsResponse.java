package com.sjtu.crm.project.dto;

import java.math.BigDecimal;
import java.util.Map;

public class ProjectStatsResponse {

    public Long totalProjects;
    public Map<String, Long> statusCounts;
    public BigDecimal plannedBudgetAmount;
    public BigDecimal usedBudgetAmount;
    public BigDecimal expectedPersonMonths;
    public BigDecimal usedPersonMonths;
    public Long overdueStageCount;
    public Long outputCount;
}
