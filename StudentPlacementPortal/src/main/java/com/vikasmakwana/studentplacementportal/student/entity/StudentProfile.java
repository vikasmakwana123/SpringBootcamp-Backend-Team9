package com.vikasmakwana.studentplacementportal.student.entity;

import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "students")
public class StudentProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="account_id", nullable=false, unique=true)
    private UserAccount account;
    @Column(name="full_name", nullable=false)
    private String fullName;
    private String rollNumber;
    private String phone;
    private String branch;
    private BigDecimal cgpa;
    private BigDecimal tenthPct;
    private BigDecimal twelfthPct;
    private Integer backlogs;
    private Integer gradYear;
    private String github;
    private String linkedin;
    private String about;
    private String resumeFileName;
    private String resumeContentType;
    @Column(columnDefinition="bytea")
    private byte[] resumeData;
    private boolean isPlaced;
    private Instant createdAt;
    private Instant updatedAt;

    protected StudentProfile() {}
    public StudentProfile(UserAccount account) {
        this.account=account; this.fullName=account.getFullName();
        this.backlogs=0; this.isPlaced=false; this.createdAt=Instant.now(); this.updatedAt=Instant.now();
    }
    @PreUpdate void touch(){ updatedAt=Instant.now(); }
    public Long getId(){return id;} public UserAccount getAccount(){return account;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getRollNumber(){return rollNumber;} public void setRollNumber(String v){rollNumber=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
    public BigDecimal getCgpa(){return cgpa;} public void setCgpa(BigDecimal v){cgpa=v;}
    public BigDecimal getTenthPct(){return tenthPct;} public void setTenthPct(BigDecimal v){tenthPct=v;}
    public BigDecimal getTwelfthPct(){return twelfthPct;} public void setTwelfthPct(BigDecimal v){twelfthPct=v;}
    public Integer getBacklogs(){return backlogs;} public void setBacklogs(Integer v){backlogs=v;}
    public Integer getGradYear(){return gradYear;} public void setGradYear(Integer v){gradYear=v;}
    public String getGithub(){return github;} public void setGithub(String v){github=v;}
    public String getLinkedin(){return linkedin;} public void setLinkedin(String v){linkedin=v;}
    public String getAbout(){return about;} public void setAbout(String v){about=v;}
    public String getResumeFileName(){return resumeFileName;} public void setResumeFileName(String v){resumeFileName=v;}
    public String getResumeContentType(){return resumeContentType;} public void setResumeContentType(String v){resumeContentType=v;}
    public byte[] getResumeData(){return resumeData;} public void setResumeData(byte[] v){resumeData=v;}
    public boolean isPlaced(){return isPlaced;} public void setPlaced(boolean v){isPlaced=v;}
}
