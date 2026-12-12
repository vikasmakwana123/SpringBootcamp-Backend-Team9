package com.vikasmakwana.studentplacementportal.student.repository;
import com.vikasmakwana.studentplacementportal.student.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface StudentSkillRepository extends JpaRepository<StudentSkill,StudentSkillId> {
 List<StudentSkill> findByStudentId(Long studentId);
 Optional<StudentSkill> findByStudentIdAndSkillId(Long studentId,Long skillId);
 void deleteByStudentIdAndSkillId(Long studentId,Long skillId);
}
