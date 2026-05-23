package com.sjtu.crm.project.dto;

import com.sjtu.crm.project.domain.ProjectMember;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MemberResponse {

    public Long id;
    public String name;
    public String role;
    public String department;
    public String email;
    public String phone;
    public BigDecimal workloadPersonMonths;
    public LocalDate joinedDate;
    public Boolean active;

    public static MemberResponse from(ProjectMember member) {
        MemberResponse response = new MemberResponse();
        response.id = member.getId();
        response.name = member.getName();
        response.role = member.getRole();
        response.department = member.getDepartment();
        response.email = member.getEmail();
        response.phone = member.getPhone();
        response.workloadPersonMonths = member.getWorkloadPersonMonths();
        response.joinedDate = member.getJoinedDate();
        response.active = member.getActive();
        return response;
    }
}
