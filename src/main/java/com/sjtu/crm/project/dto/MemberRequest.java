package com.sjtu.crm.project.dto;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

public class MemberRequest {

    @NotBlank
    public String name;

    public String role;
    public String department;
    public String email;
    public String phone;
    public BigDecimal workloadPersonMonths;
    public LocalDate joinedDate;
    public Boolean active;
}
