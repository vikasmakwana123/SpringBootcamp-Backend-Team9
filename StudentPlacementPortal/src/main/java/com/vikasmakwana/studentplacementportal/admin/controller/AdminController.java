package com.vikasmakwana.studentplacementportal.admin.controller;

import com.vikasmakwana.studentplacementportal.admin.dto.CompanyApprovalResponse;
import com.vikasmakwana.studentplacementportal.admin.dto.RejectCompanyRequest;
import com.vikasmakwana.studentplacementportal.admin.dto.StudentAdminResponse;
import com.vikasmakwana.studentplacementportal.admin.dto.StudentEnabledRequest;
import com.vikasmakwana.studentplacementportal.admin.dto.StudentEnabledResponse;
import com.vikasmakwana.studentplacementportal.admin.entity.ApprovalStatus;
import com.vikasmakwana.studentplacementportal.admin.service.AdminService;
import com.vikasmakwana.studentplacementportal.common.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/companies")
    public PageResponse<CompanyApprovalResponse> listCompanies(
            @RequestParam(required = false) ApprovalStatus approvalStatus,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        Page<CompanyApprovalResponse> companies = adminService.listCompanies(approvalStatus, pageable);
        return PageResponse.from(companies);
    }

    @PutMapping("/companies/{id}/approve")
    public CompanyApprovalResponse approveCompany(@PathVariable UUID id) {
        return adminService.approveCompany(id);
    }

    @PutMapping("/companies/{id}/reject")
    public CompanyApprovalResponse rejectCompany(
            @PathVariable UUID id,
            @Valid @RequestBody RejectCompanyRequest request
    ) {
        return adminService.rejectCompany(id, request);
    }

    @GetMapping("/students")
    public PageResponse<StudentAdminResponse> listStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean enabled,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        Page<StudentAdminResponse> students = adminService.listStudents(keyword, enabled, pageable);
        return PageResponse.from(students);
    }

    @GetMapping("/students/{id}")
    public StudentAdminResponse getStudent(@PathVariable UUID id) {
        return adminService.getStudent(id);
    }

    @PutMapping("/students/{id}/enabled")
    public StudentEnabledResponse setStudentEnabled(
            @PathVariable UUID id,
            @Valid @RequestBody StudentEnabledRequest request
    ) {
        return adminService.setStudentEnabled(id, request.enabled());
    }
}
