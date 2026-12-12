package com.vikasmakwana.studentplacementportal.student.entity;
import jakarta.persistence.*;
@Entity @Table(name="skills")
public class Skill {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 private String category;
 protected Skill(){}
 public Skill(String name,String category){this.name=name;this.category=category;}
 public Long getId(){return id;} public String getName(){return name;} public String getCategory(){return category;}
}
