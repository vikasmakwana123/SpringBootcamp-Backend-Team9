package com.vikasmakwana.studentplacementportal.student.repository;
import com.vikasmakwana.studentplacementportal.student.entity.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface SkillRepository extends JpaRepository<Skill,Long> {
 Optional<Skill> findByNameIgnoreCase(String name);
 Page<Skill> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
