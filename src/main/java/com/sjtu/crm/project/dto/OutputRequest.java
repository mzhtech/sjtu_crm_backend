package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.OutputStatus;
import com.sjtu.crm.project.domain.OutputType;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

public class OutputRequest {

    public OutputType type;
    public OutputStatus status;

    @NotBlank
    public String title;

    public String ownerName;
    public LocalDate plannedDate;
    public LocalDate completedDate;
    public String description;
}
