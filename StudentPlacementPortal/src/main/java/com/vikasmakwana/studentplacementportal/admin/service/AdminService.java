package com.vikasmakwana.studentplacementportal.admin.service;

import com.vikasmakwana.studentplacementportal.admin.dto.CompanyApprovalResponse;
import com.vikasmakwana.studentplacementportal.admin.dto.RejectCompanyRequest;
import com.vikasmakwana.studentplacementportal.admin.dto.StudentAdminResponse;
import com.vikasmakwana.studentplacementportal.admin.dto.StudentEnabledResponse;
import com.vikasmakwana.studentplacementportal.admin.entity.ApprovalStatus;
import com.vikasmakwana.studentplacementportal.admin.exception.AdminResourceNotFoundException;
import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;
import com.vikasmakwana.studentplacementportal.auth.repository.UserAccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AdminService {

    private final UserAccountRepository userAccountRepository;

    public AdminService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional(readOnly = true)
    public Page<CompanyApprovalResponse> listCompanies(ApprovalStatus approvalStatus, Pageable pageable) {
        return userAccountRepository.findCompanies(UserRole.COMPANY, approvalStatus, pageable)
                .map(this::toCompanyResponse);
    }

    @Transactional
    public CompanyApprovalResponse approveCompany(UUID id) {
        UserAccount company = findAccount(id, UserRole.COMPANY, "Company");
        company.approveCompany();
        return toCompanyResponse(company);
    }

    @Transactional
    public CompanyApprovalResponse rejectCompany(UUID id, RejectCompanyRequest request) {
        UserAccount company = findAccount(id, UserRole.COMPANY, "Company");
        company.rejectCompany(request.reason().trim());
        return toCompanyResponse(company);
    }

    @Transactional(readOnly = true)
    public Page<StudentAdminResponse> listStudents(String keyword, Boolean enabled, Pageable pageable) {
        String normalizedKeyword = keyword == null || keyword.isBlank() ? "" : keyword.trim();
        return userAccountRepository.findStudents(UserRole.STUDENT, normalizedKeyword, enabled, pageable)
                .map(this::toStudentResponse);
    }

    @Transactional(readOnly = true)
    public StudentAdminResponse getStudent(UUID id) {
        return toStudentResponse(findAccount(id, UserRole.STUDENT, "Student"));
    }

    @Transactional
    public StudentEnabledResponse setStudentEnabled(UUID id, boolean enabled) {
        UserAccount student = findAccount(id, UserRole.STUDENT, "Student");
        student.setEnabled(enabled);
        return new StudentEnabledResponse(student.getId(), student.isEnabled());
    }

    private UserAccount findAccount(UUID id, UserRole role, String resourceName) {
        return userAccountRepository.findById(id)
                .filter(account -> account.getRole() == role)
                .orElseThrow(() -> new AdminResourceNotFoundException(resourceName + " not found."));
    }

    private CompanyApprovalResponse toCompanyResponse(UserAccount account) {
        return new CompanyApprovalResponse(
                account.getId(),
                account.getFullName(),
                account.getEmail(),
                account.getApprovalStatus(),
                account.getApprovalReason()
        );
    }

    private StudentAdminResponse toStudentResponse(UserAccount account) {
        return new StudentAdminResponse(
                account.getId(),
                account.getFullName(),
                account.getEmail(),
                account.isEnabled(),
                account.getCreatedAt()
        );
    }
}
