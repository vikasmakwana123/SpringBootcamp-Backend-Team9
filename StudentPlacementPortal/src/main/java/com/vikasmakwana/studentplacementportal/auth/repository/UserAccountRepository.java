package com.vikasmakwana.studentplacementportal.auth.repository;

import com.vikasmakwana.studentplacementportal.admin.entity.ApprovalStatus;
import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {

    Optional<UserAccount> findByEmail(String email);

    @Query("""
            SELECT account FROM UserAccount account
            WHERE account.role = :role
              AND (:approvalStatus IS NULL OR account.approvalStatus = :approvalStatus)
            """)
    Page<UserAccount> findCompanies(
            @Param("role") UserRole role,
            @Param("approvalStatus") ApprovalStatus approvalStatus,
            Pageable pageable
    );

    @Query("""
            SELECT account FROM UserAccount account
            WHERE account.role = :role
              AND (:keyword = ''
                   OR LOWER(account.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(account.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:enabled IS NULL OR account.enabled = :enabled)
            """)
    Page<UserAccount> findStudents(
            @Param("role") UserRole role,
            @Param("keyword") String keyword,
            @Param("enabled") Boolean enabled,
            Pageable pageable
    );
}
