package com.sjtu.crm.project.controller;

import com.sjtu.crm.common.ApiResponse;
import com.sjtu.crm.common.PageResponse;
import com.sjtu.crm.project.domain.AttachmentCategory;
import com.sjtu.crm.project.domain.ProjectAttachment;
import com.sjtu.crm.project.domain.ProjectStatus;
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
import com.sjtu.crm.project.service.ProjectService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ApiResponse<PageResponse<ProjectResponse>> searchProjects(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ProjectStatus status,
            @PageableDefault(size = 10, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<ProjectResponse> page = projectService.searchProjects(keyword, status, pageable);
        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/stats")
    public ApiResponse<ProjectStatsResponse> getProjectStats() {
        return ApiResponse.ok(projectService.getProjectStats());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectResponse>> createProject(@Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(projectService.createProject(request)));
    }

    @GetMapping("/{projectId}")
    public ApiResponse<ProjectResponse> getProject(@PathVariable Long projectId) {
        return ApiResponse.ok(projectService.getProject(projectId));
    }

    @PutMapping("/{projectId}")
    public ApiResponse<ProjectResponse> updateProject(@PathVariable Long projectId,
                                                      @Valid @RequestBody ProjectRequest request) {
        return ApiResponse.ok(projectService.updateProject(projectId, request));
    }

    @DeleteMapping("/{projectId}")
    public ApiResponse<Void> deleteProject(@PathVariable Long projectId) {
        projectService.deleteProject(projectId);
        return ApiResponse.ok("deleted", null);
    }

    @GetMapping("/{projectId}/attachments")
    public ApiResponse<List<AttachmentResponse>> listAttachments(@PathVariable Long projectId,
                                                                 @RequestParam(required = false) AttachmentCategory category) {
        return ApiResponse.ok(projectService.listAttachments(projectId, category));
    }

    @PostMapping(value = "/{projectId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<AttachmentResponse>> uploadAttachment(@PathVariable Long projectId,
                                                                            @RequestParam(required = false) AttachmentCategory category,
                                                                            @RequestParam(required = false) String relatedType,
                                                                            @RequestParam(required = false) Long relatedId,
                                                                            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(projectService.storeAttachment(projectId, category, relatedType, relatedId, file)));
    }

    @GetMapping("/{projectId}/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long projectId,
                                                       @PathVariable Long attachmentId) {
        ProjectAttachment attachment = projectService.getAttachment(projectId, attachmentId);
        FileSystemResource resource = new FileSystemResource(Paths.get(attachment.getStoragePath()).toFile());
        String contentType = attachment.getContentType() == null
                ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                : attachment.getContentType();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodeFileName(attachment.getOriginalName()))
                .body(resource);
    }

    @DeleteMapping("/{projectId}/attachments/{attachmentId}")
    public ApiResponse<Void> deleteAttachment(@PathVariable Long projectId, @PathVariable Long attachmentId) {
        projectService.deleteAttachment(projectId, attachmentId);
        return ApiResponse.ok("deleted", null);
    }

    @GetMapping("/{projectId}/members")
    public ApiResponse<List<MemberResponse>> listMembers(@PathVariable Long projectId) {
        return ApiResponse.ok(projectService.listMembers(projectId));
    }

    @PostMapping("/{projectId}/members")
    public ResponseEntity<ApiResponse<MemberResponse>> createMember(@PathVariable Long projectId,
                                                                    @Valid @RequestBody MemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(projectService.createMember(projectId, request)));
    }

    @PutMapping("/{projectId}/members/{memberId}")
    public ApiResponse<MemberResponse> updateMember(@PathVariable Long projectId,
                                                    @PathVariable Long memberId,
                                                    @Valid @RequestBody MemberRequest request) {
        return ApiResponse.ok(projectService.updateMember(projectId, memberId, request));
    }

    @DeleteMapping("/{projectId}/members/{memberId}")
    public ApiResponse<Void> deleteMember(@PathVariable Long projectId, @PathVariable Long memberId) {
        projectService.deleteMember(projectId, memberId);
        return ApiResponse.ok("deleted", null);
    }

    @GetMapping("/{projectId}/stages")
    public ApiResponse<List<StageResponse>> listStages(@PathVariable Long projectId) {
        return ApiResponse.ok(projectService.listStages(projectId));
    }

    @PostMapping("/{projectId}/stages")
    public ResponseEntity<ApiResponse<StageResponse>> createStage(@PathVariable Long projectId,
                                                                  @Valid @RequestBody StageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(projectService.createStage(projectId, request)));
    }

    @PutMapping("/{projectId}/stages/{stageId}")
    public ApiResponse<StageResponse> updateStage(@PathVariable Long projectId,
                                                  @PathVariable Long stageId,
                                                  @Valid @RequestBody StageRequest request) {
        return ApiResponse.ok(projectService.updateStage(projectId, stageId, request));
    }

    @DeleteMapping("/{projectId}/stages/{stageId}")
    public ApiResponse<Void> deleteStage(@PathVariable Long projectId, @PathVariable Long stageId) {
        projectService.deleteStage(projectId, stageId);
        return ApiResponse.ok("deleted", null);
    }

    @GetMapping("/{projectId}/outputs")
    public ApiResponse<List<OutputResponse>> listOutputs(@PathVariable Long projectId) {
        return ApiResponse.ok(projectService.listOutputs(projectId));
    }

    @PostMapping("/{projectId}/outputs")
    public ResponseEntity<ApiResponse<OutputResponse>> createOutput(@PathVariable Long projectId,
                                                                    @Valid @RequestBody OutputRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(projectService.createOutput(projectId, request)));
    }

    @PutMapping("/{projectId}/outputs/{outputId}")
    public ApiResponse<OutputResponse> updateOutput(@PathVariable Long projectId,
                                                    @PathVariable Long outputId,
                                                    @Valid @RequestBody OutputRequest request) {
        return ApiResponse.ok(projectService.updateOutput(projectId, outputId, request));
    }

    @DeleteMapping("/{projectId}/outputs/{outputId}")
    public ApiResponse<Void> deleteOutput(@PathVariable Long projectId, @PathVariable Long outputId) {
        projectService.deleteOutput(projectId, outputId);
        return ApiResponse.ok("deleted", null);
    }

    @GetMapping("/{projectId}/daily-reports")
    public ApiResponse<List<DailyReportResponse>> listDailyReports(@PathVariable Long projectId) {
        return ApiResponse.ok(projectService.listDailyReports(projectId));
    }

    @PostMapping("/{projectId}/daily-reports")
    public ResponseEntity<ApiResponse<DailyReportResponse>> createDailyReport(@PathVariable Long projectId,
                                                                              @Valid @RequestBody DailyReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(projectService.createDailyReport(projectId, request)));
    }

    @PutMapping("/{projectId}/daily-reports/{reportId}")
    public ApiResponse<DailyReportResponse> updateDailyReport(@PathVariable Long projectId,
                                                              @PathVariable Long reportId,
                                                              @Valid @RequestBody DailyReportRequest request) {
        return ApiResponse.ok(projectService.updateDailyReport(projectId, reportId, request));
    }

    @DeleteMapping("/{projectId}/daily-reports/{reportId}")
    public ApiResponse<Void> deleteDailyReport(@PathVariable Long projectId, @PathVariable Long reportId) {
        projectService.deleteDailyReport(projectId, reportId);
        return ApiResponse.ok("deleted", null);
    }

    @GetMapping("/{projectId}/weekly-reports")
    public ApiResponse<List<WeeklyReportResponse>> listWeeklyReports(@PathVariable Long projectId) {
        return ApiResponse.ok(projectService.listWeeklyReports(projectId));
    }

    @PostMapping("/{projectId}/weekly-reports")
    public ResponseEntity<ApiResponse<WeeklyReportResponse>> createWeeklyReport(@PathVariable Long projectId,
                                                                                @Valid @RequestBody WeeklyReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(projectService.createWeeklyReport(projectId, request)));
    }

    @PutMapping("/{projectId}/weekly-reports/{reportId}")
    public ApiResponse<WeeklyReportResponse> updateWeeklyReport(@PathVariable Long projectId,
                                                                @PathVariable Long reportId,
                                                                @Valid @RequestBody WeeklyReportRequest request) {
        return ApiResponse.ok(projectService.updateWeeklyReport(projectId, reportId, request));
    }

    @DeleteMapping("/{projectId}/weekly-reports/{reportId}")
    public ApiResponse<Void> deleteWeeklyReport(@PathVariable Long projectId, @PathVariable Long reportId) {
        projectService.deleteWeeklyReport(projectId, reportId);
        return ApiResponse.ok("deleted", null);
    }

    private String encodeFileName(String fileName) {
        try {
            return URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (UnsupportedEncodingException ex) {
            return fileName;
        }
    }
}
