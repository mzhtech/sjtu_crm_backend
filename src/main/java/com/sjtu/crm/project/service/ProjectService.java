package com.sjtu.crm.project.service;

import com.sjtu.crm.common.BadRequestException;
import com.sjtu.crm.common.ResourceNotFoundException;
import com.sjtu.crm.project.domain.AttachmentCategory;
import com.sjtu.crm.project.domain.OutputStatus;
import com.sjtu.crm.project.domain.OutputType;
import com.sjtu.crm.project.domain.ProjectAttachment;
import com.sjtu.crm.project.domain.ProjectDailyReport;
import com.sjtu.crm.project.domain.ProjectMember;
import com.sjtu.crm.project.domain.ProjectOutput;
import com.sjtu.crm.project.domain.ProjectStage;
import com.sjtu.crm.project.domain.ProjectStatus;
import com.sjtu.crm.project.domain.ProjectWeeklyReport;
import com.sjtu.crm.project.domain.ResearchProject;
import com.sjtu.crm.project.domain.StageStatus;
import com.sjtu.crm.project.domain.StageType;
import com.sjtu.crm.project.dto.AttachmentResponse;
import com.sjtu.crm.project.dto.DailyReportRequest;
import com.sjtu.crm.project.dto.DailyReportResponse;
import com.sjtu.crm.project.dto.MemberRequest;
import com.sjtu.crm.project.dto.MemberResponse;
import com.sjtu.crm.project.dto.OutputRequest;
import com.sjtu.crm.project.dto.OutputResponse;
import com.sjtu.crm.project.dto.ProjectRequest;
import com.sjtu.crm.project.dto.ProjectResponse;
import com.sjtu.crm.project.dto.ProjectStatsResponse;
import com.sjtu.crm.project.dto.StageRequest;
import com.sjtu.crm.project.dto.StageResponse;
import com.sjtu.crm.project.dto.WeeklyReportRequest;
import com.sjtu.crm.project.dto.WeeklyReportResponse;
import com.sjtu.crm.project.repository.ProjectAttachmentRepository;
import com.sjtu.crm.project.repository.ProjectDailyReportRepository;
import com.sjtu.crm.project.repository.ProjectMemberRepository;
import com.sjtu.crm.project.repository.ProjectOutputRepository;
import com.sjtu.crm.project.repository.ProjectStageRepository;
import com.sjtu.crm.project.repository.ProjectWeeklyReportRepository;
import com.sjtu.crm.project.repository.ResearchProjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class ProjectService {

    private final ResearchProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final ProjectStageRepository stageRepository;
    private final ProjectOutputRepository outputRepository;
    private final ProjectDailyReportRepository dailyReportRepository;
    private final ProjectWeeklyReportRepository weeklyReportRepository;
    private final ProjectAttachmentRepository attachmentRepository;

    @Value("${app.upload.storage-dir:./uploads}")
    private String uploadStorageDir;

    @Value("${app.upload.max-file-size-bytes:52428800}")
    private Long maxFileSizeBytes;

    public ProjectService(ResearchProjectRepository projectRepository,
                          ProjectMemberRepository memberRepository,
                          ProjectStageRepository stageRepository,
                          ProjectOutputRepository outputRepository,
                          ProjectDailyReportRepository dailyReportRepository,
                          ProjectWeeklyReportRepository weeklyReportRepository,
                          ProjectAttachmentRepository attachmentRepository) {
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.stageRepository = stageRepository;
        this.outputRepository = outputRepository;
        this.dailyReportRepository = dailyReportRepository;
        this.weeklyReportRepository = weeklyReportRepository;
        this.attachmentRepository = attachmentRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> searchProjects(String keyword, ProjectStatus status, Pageable pageable) {
        return projectRepository.search(trimToNull(keyword), status, pageable).map(ProjectResponse::summaryFrom);
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long id) {
        return ProjectResponse.detailFrom(getProjectEntity(id));
    }

    @Transactional(readOnly = true)
    public ProjectStatsResponse getProjectStats() {
        List<ResearchProject> projects = projectRepository.findAll();
        ProjectStatsResponse response = new ProjectStatsResponse();
        response.totalProjects = Long.valueOf(projects.size());
        response.statusCounts = new LinkedHashMap<String, Long>();
        for (ProjectStatus status : ProjectStatus.values()) {
            response.statusCounts.put(status.name(), 0L);
        }

        BigDecimal plannedBudget = BigDecimal.ZERO;
        BigDecimal usedBudget = BigDecimal.ZERO;
        BigDecimal expectedPersonMonths = BigDecimal.ZERO;
        BigDecimal usedPersonMonths = BigDecimal.ZERO;
        long outputCount = 0L;

        for (ResearchProject project : projects) {
            String statusName = project.getStatus() == null ? ProjectStatus.DEMAND_SUBMITTED.name() : project.getStatus().name();
            response.statusCounts.put(statusName, response.statusCounts.get(statusName) + 1L);

            BigDecimal budget = zeroIfNull(project.getBudgetAmount());
            plannedBudget = plannedBudget.add(budget);
            usedBudget = usedBudget.add(budget.multiply(BigDecimal.valueOf(nullToZero(project.getProgressPercent())))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            expectedPersonMonths = expectedPersonMonths.add(zeroIfNull(project.getExpectedPersonMonths()));
            usedPersonMonths = usedPersonMonths.add(zeroIfNull(project.getUsedPersonMonths()));
            outputCount = outputCount + (project.getOutputs() == null ? 0 : project.getOutputs().size());
        }

        long overdueStageCount = 0L;
        LocalDate today = LocalDate.now();
        for (ProjectStage stage : stageRepository.findAll()) {
            if (stage.getPlannedDate() != null
                    && stage.getPlannedDate().isBefore(today)
                    && stage.getStatus() != StageStatus.DONE) {
                overdueStageCount++;
            }
        }

        response.plannedBudgetAmount = plannedBudget;
        response.usedBudgetAmount = usedBudget;
        response.expectedPersonMonths = expectedPersonMonths;
        response.usedPersonMonths = usedPersonMonths;
        response.overdueStageCount = overdueStageCount;
        response.outputCount = outputCount;
        return response;
    }

    public ProjectResponse createProject(ProjectRequest request) {
        validateProjectCodeForCreate(request.projectCode);
        ResearchProject project = new ResearchProject();
        applyProjectRequest(project, request);
        return ProjectResponse.detailFrom(projectRepository.save(project));
    }

    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        ResearchProject project = getProjectEntity(id);
        validateProjectCodeForUpdate(request.projectCode, id);
        applyProjectRequest(project, request);
        return ProjectResponse.detailFrom(projectRepository.save(project));
    }

    public void deleteProject(Long id) {
        ResearchProject project = getProjectEntity(id);
        for (ProjectAttachment attachment : attachmentRepository.findByProjectId(id)) {
            deleteAttachmentFile(attachment);
            attachmentRepository.delete(attachment);
        }
        projectRepository.delete(project);
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> listAttachments(Long projectId, AttachmentCategory category) {
        ensureProjectExists(projectId);
        List<ProjectAttachment> attachments = category == null
                ? attachmentRepository.findByProjectIdOrderByCreatedAtDescIdDesc(projectId)
                : attachmentRepository.findByProjectIdAndCategoryOrderByCreatedAtDescIdDesc(projectId, category);
        List<AttachmentResponse> responses = new ArrayList<AttachmentResponse>();
        for (ProjectAttachment attachment : attachments) {
            responses.add(AttachmentResponse.from(attachment));
        }
        return responses;
    }

    public AttachmentResponse storeAttachment(Long projectId,
                                              AttachmentCategory category,
                                              String relatedType,
                                              Long relatedId,
                                              MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("file must not be empty");
        }
        if (maxFileSizeBytes != null && file.getSize() > maxFileSizeBytes.longValue()) {
            throw new BadRequestException("file is too large");
        }

        ResearchProject project = getProjectEntity(projectId);
        String originalName = cleanFileName(file.getOriginalFilename());
        String extension = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalName.substring(dotIndex);
        }

        String storedName = UUID.randomUUID().toString().replace("-", "") + extension;
        Path projectDir = Paths.get(uploadStorageDir).toAbsolutePath().normalize().resolve(String.valueOf(projectId));
        Path target = projectDir.resolve(storedName).normalize();
        if (!target.startsWith(projectDir)) {
            throw new BadRequestException("invalid file name");
        }

        try {
            Files.createDirectories(projectDir);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BadRequestException("failed to store file");
        }

        ProjectAttachment attachment = new ProjectAttachment();
        attachment.setProject(project);
        attachment.setCategory(category == null ? AttachmentCategory.PROJECT : category);
        attachment.setRelatedType(trimToNull(relatedType));
        attachment.setRelatedId(relatedId);
        attachment.setOriginalName(originalName);
        attachment.setStoredName(storedName);
        attachment.setStoragePath(target.toString());
        attachment.setContentType(trimToNull(file.getContentType()));
        attachment.setSizeBytes(file.getSize());
        return AttachmentResponse.from(attachmentRepository.save(attachment));
    }

    @Transactional(readOnly = true)
    public ProjectAttachment getAttachment(Long projectId, Long attachmentId) {
        return attachmentRepository.findByIdAndProjectId(attachmentId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("attachment not found: " + attachmentId));
    }

    public void deleteAttachment(Long projectId, Long attachmentId) {
        ProjectAttachment attachment = getAttachment(projectId, attachmentId);
        deleteAttachmentFile(attachment);
        attachmentRepository.delete(attachment);
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers(Long projectId) {
        ensureProjectExists(projectId);
        List<MemberResponse> responses = new ArrayList<MemberResponse>();
        for (ProjectMember member : memberRepository.findByProjectIdOrderByIdAsc(projectId)) {
            responses.add(MemberResponse.from(member));
        }
        return responses;
    }

    public MemberResponse createMember(Long projectId, MemberRequest request) {
        ResearchProject project = getProjectEntity(projectId);
        ProjectMember member = new ProjectMember();
        member.setProject(project);
        applyMemberRequest(member, request);
        return MemberResponse.from(memberRepository.save(member));
    }

    public MemberResponse updateMember(Long projectId, Long memberId, MemberRequest request) {
        ProjectMember member = getMemberEntity(projectId, memberId);
        applyMemberRequest(member, request);
        return MemberResponse.from(memberRepository.save(member));
    }

    public void deleteMember(Long projectId, Long memberId) {
        ProjectMember member = getMemberEntity(projectId, memberId);
        memberRepository.delete(member);
    }

    @Transactional(readOnly = true)
    public List<StageResponse> listStages(Long projectId) {
        ensureProjectExists(projectId);
        List<StageResponse> responses = new ArrayList<StageResponse>();
        for (ProjectStage stage : stageRepository.findByProjectIdOrderBySortOrderAscPlannedDateAscIdAsc(projectId)) {
            responses.add(StageResponse.from(stage));
        }
        return responses;
    }

    public StageResponse createStage(Long projectId, StageRequest request) {
        ResearchProject project = getProjectEntity(projectId);
        ProjectStage stage = new ProjectStage();
        stage.setProject(project);
        applyStageRequest(stage, request);
        return StageResponse.from(stageRepository.save(stage));
    }

    public StageResponse updateStage(Long projectId, Long stageId, StageRequest request) {
        ProjectStage stage = getStageEntity(projectId, stageId);
        applyStageRequest(stage, request);
        return StageResponse.from(stageRepository.save(stage));
    }

    public void deleteStage(Long projectId, Long stageId) {
        ProjectStage stage = getStageEntity(projectId, stageId);
        stageRepository.delete(stage);
    }

    @Transactional(readOnly = true)
    public List<OutputResponse> listOutputs(Long projectId) {
        ensureProjectExists(projectId);
        List<OutputResponse> responses = new ArrayList<OutputResponse>();
        for (ProjectOutput output : outputRepository.findByProjectIdOrderByPlannedDateAscIdAsc(projectId)) {
            responses.add(OutputResponse.from(output));
        }
        return responses;
    }

    public OutputResponse createOutput(Long projectId, OutputRequest request) {
        ResearchProject project = getProjectEntity(projectId);
        ProjectOutput output = new ProjectOutput();
        output.setProject(project);
        applyOutputRequest(output, request);
        return OutputResponse.from(outputRepository.save(output));
    }

    public OutputResponse updateOutput(Long projectId, Long outputId, OutputRequest request) {
        ProjectOutput output = getOutputEntity(projectId, outputId);
        applyOutputRequest(output, request);
        return OutputResponse.from(outputRepository.save(output));
    }

    public void deleteOutput(Long projectId, Long outputId) {
        ProjectOutput output = getOutputEntity(projectId, outputId);
        outputRepository.delete(output);
    }

    @Transactional(readOnly = true)
    public List<DailyReportResponse> listDailyReports(Long projectId) {
        ensureProjectExists(projectId);
        List<DailyReportResponse> responses = new ArrayList<DailyReportResponse>();
        for (ProjectDailyReport report : dailyReportRepository.findByProjectIdOrderByReportDateDescIdDesc(projectId)) {
            responses.add(DailyReportResponse.from(report));
        }
        return responses;
    }

    public DailyReportResponse createDailyReport(Long projectId, DailyReportRequest request) {
        ResearchProject project = getProjectEntity(projectId);
        ProjectDailyReport report = new ProjectDailyReport();
        report.setProject(project);
        applyDailyReportRequest(report, request);
        return DailyReportResponse.from(dailyReportRepository.save(report));
    }

    public DailyReportResponse updateDailyReport(Long projectId, Long reportId, DailyReportRequest request) {
        ProjectDailyReport report = getDailyReportEntity(projectId, reportId);
        applyDailyReportRequest(report, request);
        return DailyReportResponse.from(dailyReportRepository.save(report));
    }

    public void deleteDailyReport(Long projectId, Long reportId) {
        ProjectDailyReport report = getDailyReportEntity(projectId, reportId);
        dailyReportRepository.delete(report);
    }

    @Transactional(readOnly = true)
    public List<WeeklyReportResponse> listWeeklyReports(Long projectId) {
        ensureProjectExists(projectId);
        List<WeeklyReportResponse> responses = new ArrayList<WeeklyReportResponse>();
        for (ProjectWeeklyReport report : weeklyReportRepository.findByProjectIdOrderByWeekStartDescIdDesc(projectId)) {
            responses.add(WeeklyReportResponse.from(report));
        }
        return responses;
    }

    public WeeklyReportResponse createWeeklyReport(Long projectId, WeeklyReportRequest request) {
        ResearchProject project = getProjectEntity(projectId);
        ProjectWeeklyReport report = new ProjectWeeklyReport();
        report.setProject(project);
        applyWeeklyReportRequest(report, request);
        return WeeklyReportResponse.from(weeklyReportRepository.save(report));
    }

    public WeeklyReportResponse updateWeeklyReport(Long projectId, Long reportId, WeeklyReportRequest request) {
        ProjectWeeklyReport report = getWeeklyReportEntity(projectId, reportId);
        applyWeeklyReportRequest(report, request);
        return WeeklyReportResponse.from(weeklyReportRepository.save(report));
    }

    public void deleteWeeklyReport(Long projectId, Long reportId) {
        ProjectWeeklyReport report = getWeeklyReportEntity(projectId, reportId);
        weeklyReportRepository.delete(report);
    }

    private ResearchProject getProjectEntity(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("project not found: " + id));
    }

    private void ensureProjectExists(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("project not found: " + projectId);
        }
    }

    private ProjectMember getMemberEntity(Long projectId, Long memberId) {
        return memberRepository.findByIdAndProjectId(memberId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("member not found: " + memberId));
    }

    private ProjectStage getStageEntity(Long projectId, Long stageId) {
        return stageRepository.findByIdAndProjectId(stageId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("stage not found: " + stageId));
    }

    private ProjectOutput getOutputEntity(Long projectId, Long outputId) {
        return outputRepository.findByIdAndProjectId(outputId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("output not found: " + outputId));
    }

    private ProjectDailyReport getDailyReportEntity(Long projectId, Long reportId) {
        return dailyReportRepository.findByIdAndProjectId(reportId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("daily report not found: " + reportId));
    }

    private ProjectWeeklyReport getWeeklyReportEntity(Long projectId, Long reportId) {
        return weeklyReportRepository.findByIdAndProjectId(reportId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("weekly report not found: " + reportId));
    }

    private void applyProjectRequest(ResearchProject project, ProjectRequest request) {
        project.setName(trimToNull(request.name));
        project.setProjectCode(trimToNull(request.projectCode));
        project.setStatus(request.status == null ? ProjectStatus.DEMAND_SUBMITTED : request.status);
        project.setCategory(trimToNull(request.category));
        project.setLevel(trimToNull(request.level));
        project.setSource(trimToNull(request.source));
        project.setType(trimToNull(request.type));
        project.setDemandUnit(trimToNull(request.demandUnit));
        project.setDemandContactName(trimToNull(request.demandContactName));
        project.setDemandContactPhone(trimToNull(request.demandContactPhone));
        project.setExecutionDepartment(trimToNull(request.executionDepartment));
        project.setPrincipalName(trimToNull(request.principalName));
        project.setPrincipalDepartment(trimToNull(request.principalDepartment));
        project.setPrincipalEmail(trimToNull(request.principalEmail));
        project.setPrincipalPhone(trimToNull(request.principalPhone));
        project.setBudgetAmount(request.budgetAmount);
        project.setExpectedPersonMonths(request.expectedPersonMonths);
        project.setUsedPersonMonths(request.usedPersonMonths);
        project.setStartDate(request.startDate);
        project.setEndDate(request.endDate);
        project.setActualEndDate(request.actualEndDate);
        project.setProgressPercent(request.progressPercent == null ? 0 : request.progressPercent);
        project.setTags(trimToNull(request.tags));
        project.setResearchDirection(trimToNull(request.researchDirection));
        project.setResearchBackground(trimToNull(request.researchBackground));
        project.setSummary(trimToNull(request.summary));
    }

    private void applyMemberRequest(ProjectMember member, MemberRequest request) {
        member.setName(trimToNull(request.name));
        member.setRole(trimToNull(request.role));
        member.setDepartment(trimToNull(request.department));
        member.setEmail(trimToNull(request.email));
        member.setPhone(trimToNull(request.phone));
        member.setWorkloadPersonMonths(request.workloadPersonMonths);
        member.setJoinedDate(request.joinedDate);
        member.setActive(request.active == null ? true : request.active);
    }

    private void applyStageRequest(ProjectStage stage, StageRequest request) {
        stage.setName(trimToNull(request.name));
        stage.setType(request.type == null ? StageType.TIMELINE : request.type);
        stage.setStatus(request.status == null ? StageStatus.NOT_STARTED : request.status);
        stage.setPlannedDate(request.plannedDate);
        stage.setCompletedDate(request.completedDate);
        stage.setSortOrder(request.sortOrder == null ? 0 : request.sortOrder);
        stage.setRemark(trimToNull(request.remark));
    }

    private void applyOutputRequest(ProjectOutput output, OutputRequest request) {
        output.setType(request.type == null ? OutputType.OTHER : request.type);
        output.setStatus(request.status == null ? OutputStatus.PLANNED : request.status);
        output.setTitle(trimToNull(request.title));
        output.setOwnerName(trimToNull(request.ownerName));
        output.setPlannedDate(request.plannedDate);
        output.setCompletedDate(request.completedDate);
        output.setDescription(trimToNull(request.description));
    }

    private void applyDailyReportRequest(ProjectDailyReport report, DailyReportRequest request) {
        report.setReportDate(request.reportDate);
        report.setCreatedBy(trimToNull(request.createdBy));
        report.setWorkHours(request.workHours);
        report.setContent(trimToNull(request.content));
        report.setRisk(trimToNull(request.risk));
        report.setNextPlan(trimToNull(request.nextPlan));
    }

    private void applyWeeklyReportRequest(ProjectWeeklyReport report, WeeklyReportRequest request) {
        if (request.weekStart != null && request.weekEnd != null && request.weekEnd.isBefore(request.weekStart)) {
            throw new BadRequestException("weekEnd must not be before weekStart");
        }
        report.setWeekStart(request.weekStart);
        report.setWeekEnd(request.weekEnd);
        report.setCreatedBy(trimToNull(request.createdBy));
        report.setCompletionPercent(request.completionPercent);
        report.setSummary(trimToNull(request.summary));
        report.setRisk(trimToNull(request.risk));
        report.setNextWeekPlan(trimToNull(request.nextWeekPlan));
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private int nullToZero(Integer value) {
        return value == null ? 0 : value.intValue();
    }

    private String cleanFileName(String value) {
        String name = StringUtils.hasText(value) ? value.trim() : "attachment";
        name = name.replace("\\", "_").replace("/", "_");
        if (name.length() > 180) {
            int dotIndex = name.lastIndexOf('.');
            String extension = dotIndex >= 0 ? name.substring(dotIndex) : "";
            name = name.substring(0, Math.min(160, name.length())) + extension;
        }
        return name;
    }

    private void deleteAttachmentFile(ProjectAttachment attachment) {
        if (!StringUtils.hasText(attachment.getStoragePath())) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(attachment.getStoragePath()));
        } catch (IOException ignored) {
        }
    }

    private void validateProjectCodeForCreate(String projectCode) {
        String code = trimToNull(projectCode);
        if (code != null && projectRepository.existsByProjectCode(code)) {
            throw new BadRequestException("projectCode already exists: " + code);
        }
    }

    private void validateProjectCodeForUpdate(String projectCode, Long projectId) {
        String code = trimToNull(projectCode);
        if (code != null && projectRepository.existsByProjectCodeAndIdNot(code, projectId)) {
            throw new BadRequestException("projectCode already exists: " + code);
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
