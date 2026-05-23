package com.sjtu.crm.config;

import com.sjtu.crm.project.domain.OutputStatus;
import com.sjtu.crm.project.domain.OutputType;
import com.sjtu.crm.project.domain.ProjectDailyReport;
import com.sjtu.crm.project.domain.ProjectMember;
import com.sjtu.crm.project.domain.ProjectOutput;
import com.sjtu.crm.project.domain.ProjectStage;
import com.sjtu.crm.project.domain.ProjectStatus;
import com.sjtu.crm.project.domain.ProjectWeeklyReport;
import com.sjtu.crm.project.domain.ResearchProject;
import com.sjtu.crm.project.domain.StageStatus;
import com.sjtu.crm.project.domain.StageType;
import com.sjtu.crm.project.repository.ProjectDailyReportRepository;
import com.sjtu.crm.project.repository.ProjectMemberRepository;
import com.sjtu.crm.project.repository.ProjectOutputRepository;
import com.sjtu.crm.project.repository.ProjectStageRepository;
import com.sjtu.crm.project.repository.ProjectWeeklyReportRepository;
import com.sjtu.crm.project.repository.ResearchProjectRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DemoDataInitializer {

    @Bean
    @ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
    public CommandLineRunner seedDemoData(ResearchProjectRepository projectRepository,
                                          ProjectMemberRepository memberRepository,
                                          ProjectStageRepository stageRepository,
                                          ProjectOutputRepository outputRepository,
                                          ProjectDailyReportRepository dailyReportRepository,
                                          ProjectWeeklyReportRepository weeklyReportRepository) {
        return args -> {
            if (projectRepository.count() > 0) {
                return;
            }

            ResearchProject pytorch = createProject(
                    "测试项目pytorch移植",
                    "SJTU-AI-2026-001",
                    ProjectStatus.ACTIVE,
                    "开发项目",
                    "重点",
                    "电院",
                    "数据业务部",
                    "罗瑶",
                    new BigDecimal("180.00"),
                    new BigDecimal("24.00"),
                    new BigDecimal("12.50"),
                    58,
                    "将 PyTorch 训练与推理链路迁移适配到昇腾平台，完成算子验证、性能压测和交付文档。",
                    LocalDate.of(2026, 2, 10),
                    LocalDate.of(2026, 9, 30));
            projectRepository.save(pytorch);
            addDefaultChildren(pytorch, memberRepository, stageRepository, outputRepository, dailyReportRepository, weeklyReportRepository);

            ResearchProject knowledge = createProject(
                    "智慧校园知识图谱",
                    "SJTU-KG-2026-002",
                    ProjectStatus.APPROVAL_PENDING,
                    "科研协同",
                    "院级",
                    "计算机学院",
                    "AI 使能服务部",
                    "李明",
                    new BigDecimal("86.00"),
                    new BigDecimal("8.50"),
                    new BigDecimal("1.50"),
                    12,
                    "面向科研管理、师生服务和知识发现建设校园知识图谱，当前处于审批流转阶段。",
                    LocalDate.of(2026, 3, 28),
                    LocalDate.of(2026, 11, 30));
            projectRepository.save(knowledge);
            addStage(knowledge, stageRepository, "项目申请", StageType.TIMELINE, StageStatus.DONE, LocalDate.of(2026, 3, 28), 1, "申请材料已提交");
            addStage(knowledge, stageRepository, "计算部审核", StageType.TIMELINE, StageStatus.IN_PROGRESS, LocalDate.of(2026, 5, 30), 2, "等待审核意见");

            ResearchProject mobile = createProject(
                    "缴费移动端",
                    "SJTU-PAY-2025-008",
                    ProjectStatus.APPROVED,
                    "应用系统",
                    "校级",
                    "网信中心",
                    "数据业务部",
                    "张华",
                    new BigDecimal("120.00"),
                    new BigDecimal("16.00"),
                    new BigDecimal("4.25"),
                    35,
                    "建设统一移动缴费入口，覆盖缴费、票据查询、消息提醒和数据对账。",
                    LocalDate.of(2025, 10, 8),
                    LocalDate.of(2026, 7, 30));
            projectRepository.save(mobile);
            addStage(mobile, stageRepository, "原型确认", StageType.MILESTONE, StageStatus.DONE, LocalDate.of(2025, 11, 15), 1, "完成移动端核心流程");
            addStage(mobile, stageRepository, "联调测试", StageType.MILESTONE, StageStatus.IN_PROGRESS, LocalDate.of(2026, 6, 20), 2, "与支付平台进行接口联调");

            ResearchProject archive = createProject(
                    "科研成果转化平台",
                    "SJTU-TRANS-2025-003",
                    ProjectStatus.COMPLETED,
                    "平台建设",
                    "重点",
                    "医学院",
                    "成果转化部",
                    "陈佳",
                    new BigDecimal("240.00"),
                    new BigDecimal("30.00"),
                    new BigDecimal("28.50"),
                    100,
                    "面向成果征集、专家评估、企业撮合和合同跟踪的全流程管理平台。",
                    LocalDate.of(2025, 1, 8),
                    LocalDate.of(2025, 12, 20));
            archive.setActualEndDate(LocalDate.of(2025, 12, 18));
            projectRepository.save(archive);
            addStage(archive, stageRepository, "项目结项", StageType.ACCEPTANCE, StageStatus.DONE, LocalDate.of(2025, 12, 18), 1, "通过验收");
        };
    }

    private ResearchProject createProject(String name,
                                          String code,
                                          ProjectStatus status,
                                          String type,
                                          String level,
                                          String demandUnit,
                                          String executionDepartment,
                                          String principalName,
                                          BigDecimal budget,
                                          BigDecimal expectedPm,
                                          BigDecimal usedPm,
                                          Integer progress,
                                          String summary,
                                          LocalDate start,
                                          LocalDate end) {
        ResearchProject project = new ResearchProject();
        project.setName(name);
        project.setProjectCode(code);
        project.setStatus(status);
        project.setCategory("AI 使能服务");
        project.setLevel(level);
        project.setSource("交我办");
        project.setType(type);
        project.setDemandUnit(demandUnit);
        project.setDemandContactName("王老师");
        project.setDemandContactPhone("021-54740000");
        project.setExecutionDepartment(executionDepartment);
        project.setPrincipalName(principalName);
        project.setPrincipalDepartment(executionDepartment);
        project.setPrincipalEmail("owner@sjtudemo.edu.cn");
        project.setPrincipalPhone("13800000000");
        project.setBudgetAmount(budget);
        project.setExpectedPersonMonths(expectedPm);
        project.setUsedPersonMonths(usedPm);
        project.setStartDate(start);
        project.setEndDate(end);
        project.setProgressPercent(progress);
        project.setTags("AI,科研管理,重点项目");
        project.setResearchDirection("科研服务数字化与 AI 使能");
        project.setResearchBackground("围绕学校科研协同、管理提效和平台能力沉淀开展建设。");
        project.setSummary(summary);
        return project;
    }

    private void addDefaultChildren(ResearchProject project,
                                    ProjectMemberRepository memberRepository,
                                    ProjectStageRepository stageRepository,
                                    ProjectOutputRepository outputRepository,
                                    ProjectDailyReportRepository dailyReportRepository,
                                    ProjectWeeklyReportRepository weeklyReportRepository) {
        addMember(project, memberRepository, "罗瑶", "项目负责人", "数据业务部", "6.50");
        addMember(project, memberRepository, "张明", "算法工程师", "AI 使能服务部", "4.00");
        addMember(project, memberRepository, "王星泽", "后端工程师", "数据业务部", "2.00");

        addStage(project, stageRepository, "#1 里程碑1-完成昇腾适配", StageType.MILESTONE, StageStatus.DONE, LocalDate.of(2026, 4, 30), 1, "完成基础算子兼容");
        addStage(project, stageRepository, "#2 完成性能压测", StageType.MILESTONE, StageStatus.IN_PROGRESS, LocalDate.of(2026, 6, 15), 2, "进行模型推理性能基准测试");
        addStage(project, stageRepository, "验收目标-输出迁移手册", StageType.ACCEPTANCE, StageStatus.NOT_STARTED, LocalDate.of(2026, 8, 30), 3, "提交用户手册和部署手册");

        addOutput(project, outputRepository, OutputType.TECHNICAL_REPORT, OutputStatus.IN_PROGRESS, "PyTorch 昇腾迁移技术报告", "罗瑶", LocalDate.of(2026, 6, 20));
        addOutput(project, outputRepository, OutputType.PAPER, OutputStatus.PLANNED, "异构 AI 平台迁移实践论文", "张明", LocalDate.of(2026, 8, 10));

        addDailyReport(project, dailyReportRepository, LocalDate.of(2026, 3, 28), "罗瑶", "完成环境初始化与首个算子验证。", "驱动版本差异需要固定基线。", "继续验证模型推理链路。");
        addDailyReport(project, dailyReportRepository, LocalDate.of(2026, 4, 14), "张明", "启动迁移实验分支，统一周报模板。", "暂无阻塞。", "补充性能指标采集。");
        addWeeklyReport(project, weeklyReportRepository, LocalDate.of(2026, 3, 23), LocalDate.of(2026, 3, 29), "罗瑶", 25, "完成迁移范围确认和环境搭建。", "依赖版本存在冲突。", "推进算子兼容和样例验证。");
        addWeeklyReport(project, weeklyReportRepository, LocalDate.of(2026, 3, 30), LocalDate.of(2026, 4, 5), "张明", 38, "完成首轮模型迁移测试。", "显存占用高于预期。", "开展性能压测并整理问题清单。");
    }

    private void addMember(ResearchProject project, ProjectMemberRepository repository, String name, String role, String department, String workload) {
        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setName(name);
        member.setRole(role);
        member.setDepartment(department);
        member.setEmail(name + "@sjtudemo.edu.cn");
        member.setPhone("13800000000");
        member.setWorkloadPersonMonths(new BigDecimal(workload));
        member.setJoinedDate(project.getStartDate());
        repository.save(member);
    }

    private void addStage(ResearchProject project, ProjectStageRepository repository, String name, StageType type, StageStatus status, LocalDate date, int order, String remark) {
        ProjectStage stage = new ProjectStage();
        stage.setProject(project);
        stage.setName(name);
        stage.setType(type);
        stage.setStatus(status);
        stage.setPlannedDate(date);
        stage.setSortOrder(order);
        stage.setRemark(remark);
        repository.save(stage);
    }

    private void addOutput(ResearchProject project, ProjectOutputRepository repository, OutputType type, OutputStatus status, String title, String owner, LocalDate date) {
        ProjectOutput output = new ProjectOutput();
        output.setProject(project);
        output.setType(type);
        output.setStatus(status);
        output.setTitle(title);
        output.setOwnerName(owner);
        output.setPlannedDate(date);
        output.setDescription("按项目验收要求持续维护。");
        repository.save(output);
    }

    private void addDailyReport(ResearchProject project, ProjectDailyReportRepository repository, LocalDate date, String createdBy, String content, String risk, String nextPlan) {
        ProjectDailyReport report = new ProjectDailyReport();
        report.setProject(project);
        report.setReportDate(date);
        report.setCreatedBy(createdBy);
        report.setWorkHours(new BigDecimal("7.50"));
        report.setContent(content);
        report.setRisk(risk);
        report.setNextPlan(nextPlan);
        repository.save(report);
    }

    private void addWeeklyReport(ResearchProject project, ProjectWeeklyReportRepository repository, LocalDate weekStart, LocalDate weekEnd, String createdBy, Integer percent, String summary, String risk, String nextPlan) {
        ProjectWeeklyReport report = new ProjectWeeklyReport();
        report.setProject(project);
        report.setWeekStart(weekStart);
        report.setWeekEnd(weekEnd);
        report.setCreatedBy(createdBy);
        report.setCompletionPercent(percent);
        report.setSummary(summary);
        report.setRisk(risk);
        report.setNextWeekPlan(nextPlan);
        repository.save(report);
    }
}
