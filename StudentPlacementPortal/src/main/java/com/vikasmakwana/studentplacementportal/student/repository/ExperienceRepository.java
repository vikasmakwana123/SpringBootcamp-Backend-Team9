package com.vikasmakwana.studentplacementportal.student.repository;
import com.vikasmakwana.studentplacementportal.student.entity.Experience;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ExperienceRepository extends JpaRepository<Experience,Long> {
 List<Experience> findByStudentIdOrderByStartDateDesc(Long studentId);
 Optional<Experience> findByIdAndStudentId(Long id,Long studentId);
}
