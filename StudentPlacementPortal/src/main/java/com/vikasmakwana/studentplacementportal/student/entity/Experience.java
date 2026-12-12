package com.vikasmakwana.studentplacementportal.student.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="student_experiences")
public class Experience {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id",nullable=false) private StudentProfile student;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private ExperienceType type;
 @Column(nullable=false) private String title; private String description; private String url;
 private LocalDate startDate; private LocalDate endDate;
 protected Experience(){}
 public Experience(StudentProfile student,ExperienceType type,String title,String description,String url,LocalDate startDate,LocalDate endDate){this.student=student;this.type=type;this.title=title;this.description=description;this.url=url;this.startDate=startDate;this.endDate=endDate;}
 public Long getId(){return id;} public ExperienceType getType(){return type;} public void setType(ExperienceType v){type=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getUrl(){return url;} public void setUrl(String v){url=v;} public LocalDate getStartDate(){return startDate;} public void setStartDate(LocalDate v){startDate=v;}
 public LocalDate getEndDate(){return endDate;} public void setEndDate(LocalDate v){endDate=v;}
}
