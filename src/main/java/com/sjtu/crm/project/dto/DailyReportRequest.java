package com.sjtu.crm.project.dto;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DailyReportRequest {

    @NotNull
    public LocalDate reportDate;

    public String createdBy;
    public BigDecimal workHours;
    public String content;
    public String risk;
    public String nextPlan;
}
