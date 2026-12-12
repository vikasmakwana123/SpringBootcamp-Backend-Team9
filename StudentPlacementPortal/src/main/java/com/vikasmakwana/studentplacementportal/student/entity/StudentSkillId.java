package com.vikasmakwana.studentplacementportal.student.entity;
import java.io.Serializable;
import java.util.Objects;
public class StudentSkillId implements Serializable {
 private Long student; private Long skill;
 public StudentSkillId(){}
 public StudentSkillId(Long student,Long skill){this.student=student;this.skill=skill;}
 public boolean equals(Object o){if(this==o)return true;if(!(o instanceof StudentSkillId x))return false;return Objects.equals(student,x.student)&&Objects.equals(skill,x.skill);}
 public int hashCode(){return Objects.hash(student,skill);}
}
