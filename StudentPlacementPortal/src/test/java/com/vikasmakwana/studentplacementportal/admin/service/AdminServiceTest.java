package com.vikasmakwana.studentplacementportal.admin.service;

import com.vikasmakwana.studentplacementportal.admin.dto.RejectCompanyRequest;
import com.vikasmakwana.studentplacementportal.admin.entity.ApprovalStatus;
import com.vikasmakwana.studentplacementportal.admin.exception.AdminResourceNotFoundException;
import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;
import com.vikasmakwana.studentplacementportal.auth.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private AdminService adminService;

    @Test
    void approvingCompanyChangesItsApprovalStatus() {
        UUID companyId = UUID.randomUUID();
        UserAccount company = companyAccount();
        when(userAccountRepository.findById(companyId)).thenReturn(Optional.of(company));

        var response = adminService.approveCompany(companyId);

        assertEquals(ApprovalStatus.APPROVED, response.approvalStatus());
    }

    @Test
    void rejectingCompanyTrimsAndPersistsReason() {
        UUID companyId = UUID.randomUUID();
        UserAccount company = companyAccount();
        when(userAccountRepository.findById(companyId)).thenReturn(Optional.of(company));

        var response = adminService.rejectCompany(companyId, new RejectCompanyRequest("  Missing details  "));

        assertEquals(ApprovalStatus.REJECTED, response.approvalStatus());
        assertEquals("Missing details", response.rejectionReason());
    }

    @Test
    void adminCannotModerateAStudentAsACompany() {
        UUID studentId = UUID.randomUUID();
        UserAccount student = new UserAccount("Student", "student@example.com", "hash", UserRole.STUDENT);
        when(userAccountRepository.findById(studentId)).thenReturn(Optional.of(student));

        assertThrows(AdminResourceNotFoundException.class, () -> adminService.approveCompany(studentId));
    }

    private UserAccount companyAccount() {
        return new UserAccount("Acme Tech", "hr@acme.com", "hash", UserRole.COMPANY);
    }
}
