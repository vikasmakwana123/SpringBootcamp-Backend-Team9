package com.vikasmakwana.studentplacementportal.student.repository;
import com.vikasmakwana.studentplacementportal.student.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface StudentProfileRepository extends JpaRepository<StudentProfile,Long> {
 Optional<StudentProfile> findByAccount_Id(UUID accountId);
}
