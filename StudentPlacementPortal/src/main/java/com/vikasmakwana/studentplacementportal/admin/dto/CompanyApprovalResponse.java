package com.vikasmakwana.studentplacementportal.admin.dto;

import com.vikasmakwana.studentplacementportal.admin.entity.ApprovalStatus;

import java.util.UUID;

public record CompanyApprovalResponse(
        UUID id,
        String name,
        String email,
        ApprovalStatus approvalStatus,
        String rejectionReason
) {
}
