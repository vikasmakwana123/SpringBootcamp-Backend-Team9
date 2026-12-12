package com.vikasmakwana.studentplacementportal.student.entity;
import jakarta.persistence.*;
@Entity @Table(name="student_skills")
@IdClass(StudentSkillId.class)
public class StudentSkill {
 @Id @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id") private StudentProfile student;
 @Id @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="skill_id") private Skill skill;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private SkillLevel level;
 protected StudentSkill(){}
 public StudentSkill(StudentProfile student,Skill skill,SkillLevel level){this.student=student;this.skill=skill;this.level=level;}
 public StudentProfile getStudent(){return student;} public Skill getSkill(){return skill;}
 public SkillLevel getLevel(){return level;} public void setLevel(SkillLevel level){this.level=level;}
}
