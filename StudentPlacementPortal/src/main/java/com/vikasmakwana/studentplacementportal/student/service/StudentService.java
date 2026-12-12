package com.vikasmakwana.studentplacementportal.student.service;

import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.repository.UserAccountRepository;
import com.vikasmakwana.studentplacementportal.auth.service.JwtService;
import com.vikasmakwana.studentplacementportal.student.dto.StudentDtos.*;
import com.vikasmakwana.studentplacementportal.student.entity.*;
import com.vikasmakwana.studentplacementportal.student.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Service
public class StudentService {
    private final StudentProfileRepository profiles;
    private final UserAccountRepository accounts;
    private final SkillRepository skills;
    private final StudentSkillRepository studentSkills;
    private final ExperienceRepository experiences;

    public StudentService(StudentProfileRepository profiles, UserAccountRepository accounts,
                          SkillRepository skills, StudentSkillRepository studentSkills,
                          ExperienceRepository experiences) {
        this.profiles=profiles; this.accounts=accounts; this.skills=skills;
 this.studentSkills=studentSkills; this.experiences=experiences;
    }

    private StudentProfile requireProfile(JwtService.TokenIdentity identity) {
        UserAccount account=accounts.findById(identity.userId()).orElseThrow(() -> new AccessDeniedException("User not found"));
        return profiles.findByAccount_Id(account.getId()).orElseGet(() -> profiles.save(new StudentProfile(account)));
    }

    @Transactional(readOnly=true)
    public ProfileResponse profile(JwtService.TokenIdentity identity) {
        return toProfile(requireProfile(identity));
    }
    @Transactional
    public ProfileResponse updateProfile(JwtService.TokenIdentity identity, UpdateProfileRequest r) {
        StudentProfile p=requireProfile(identity);
        if(r.fullName()!=null)p.setFullName(r.fullName());
        if(r.rollNumber()!=null)p.setRollNumber(r.rollNumber());
        if(r.phone()!=null)p.setPhone(r.phone()); if(r.branch()!=null)p.setBranch(r.branch());
        if(r.cgpa()!=null)p.setCgpa(r.cgpa()); if(r.tenthPct()!=null)p.setTenthPct(r.tenthPct());
        if(r.twelfthPct()!=null)p.setTwelfthPct(r.twelfthPct()); if(r.backlogs()!=null)p.setBacklogs(r.backlogs());
        if(r.gradYear()!=null)p.setGradYear(r.gradYear()); if(r.github()!=null)p.setGithub(r.github());
        if(r.linkedin()!=null)p.setLinkedin(r.linkedin()); if(r.about()!=null)p.setAbout(r.about());
        return toProfile(profiles.save(p));
    }

    private ProfileResponse toProfile(StudentProfile p){
        int completion=0;
        if(p.getFullName()!=null&&!p.getFullName().isBlank())completion+=15;
        if(p.getRollNumber()!=null)completion+=10; if(p.getPhone()!=null)completion+=10;
        if(p.getBranch()!=null)completion+=10; if(p.getCgpa()!=null)completion+=10;
        if(p.getTenthPct()!=null)completion+=5; if(p.getTwelfthPct()!=null)completion+=5;
        if(p.getGradYear()!=null)completion+=10; if(p.getGithub()!=null)completion+=5;
        if(p.getLinkedin()!=null)completion+=5; if(p.getAbout()!=null)completion+=5;
        if(p.getResumeFileName()!=null)completion+=10;
        return new ProfileResponse(p.getId(),p.getAccount().getEmail(),p.getFullName(),p.getRollNumber(),
          p.getPhone(),p.getBranch(),p.getCgpa(),p.getTenthPct(),p.getTwelfthPct(),p.getBacklogs(),
          p.getGradYear(),p.getGithub(),p.getLinkedin(),p.getAbout(),
          p.getResumeFileName()==null?null:"/api/student/resume",p.isPlaced(),Math.min(completion,100));
    }

    @Transactional
    public ResumeUploadResponse uploadResume(JwtService.TokenIdentity identity,MultipartFile file) throws IOException {
        if(file.isEmpty()) throw new IllegalArgumentException("Resume file is required");
        if(file.getSize()>5*1024*1024) throw new IllegalArgumentException("Resume must not exceed 5 MB");
        if(!"application/pdf".equalsIgnoreCase(file.getContentType())) throw new IllegalArgumentException("Resume must be a PDF");
        StudentProfile p=requireProfile(identity);
        p.setResumeFileName(file.getOriginalFilename()); p.setResumeContentType(file.getContentType()); p.setResumeData(file.getBytes());
        profiles.save(p);
        return new ResumeUploadResponse("/api/student/resume",file.getOriginalFilename());
    }
    public StudentProfile resumeProfile(JwtService.TokenIdentity identity){
        return requireProfile(identity);
    }
    @Transactional(readOnly=true)
    public List<StudentSkillResponse> skills(JwtService.TokenIdentity identity){
        StudentProfile p=requireProfile(identity);
        return studentSkills.findByStudentId(p.getId()).stream().map(s->new StudentSkillResponse(s.getSkill().getId(),s.getSkill().getName(),s.getSkill().getCategory(),s.getLevel())).toList();
    }
    @Transactional
    public StudentSkillResponse addSkill(JwtService.TokenIdentity identity,AddSkillRequest r){
        StudentProfile p=requireProfile(identity);
        Skill skill=skills.findById(r.skillId()).orElseThrow(() -> new NoSuchElementException("Skill "+r.skillId()+" not found"));
        if(studentSkills.findByStudentIdAndSkillId(p.getId(),skill.getId()).isPresent()) throw new IllegalStateException("Student already has this skill");
        StudentSkill s=studentSkills.save(new StudentSkill(p,skill,r.level()));
        return new StudentSkillResponse(skill.getId(),skill.getName(),skill.getCategory(),s.getLevel());
    }
    @Transactional
    public StudentSkillResponse updateSkill(JwtService.TokenIdentity identity,Long skillId,UpdateSkillRequest r){
        StudentProfile p=requireProfile(identity);
        StudentSkill s=studentSkills.findByStudentIdAndSkillId(p.getId(),skillId).orElseThrow(() -> new NoSuchElementException("Skill not found"));
        s.setLevel(r.level()); s=studentSkills.save(s);
        return new StudentSkillResponse(s.getSkill().getId(),s.getSkill().getName(),s.getSkill().getCategory(),s.getLevel());
    }
    @Transactional
    public void deleteSkill(JwtService.TokenIdentity identity,Long skillId){
        StudentProfile p=requireProfile(identity);
        studentSkills.deleteByStudentIdAndSkillId(p.getId(),skillId);
    }
    @Transactional(readOnly=true)
    public List<ExperienceResponse> experiences(JwtService.TokenIdentity identity){
        StudentProfile p=requireProfile(identity);
        return experiences.findByStudentIdOrderByStartDateDesc(p.getId()).stream().map(this::toExperience).toList();
    }
    @Transactional
    public ExperienceResponse addExperience(JwtService.TokenIdentity identity,ExperienceRequest r){
        StudentProfile p=requireProfile(identity);
        return toExperience(experiences.save(new Experience(p,r.type(),r.title(),r.description(),r.url(),r.startDate(),r.endDate())));
    }
    @Transactional
    public ExperienceResponse updateExperience(JwtService.TokenIdentity identity,Long id,ExperienceRequest r){
        StudentProfile p=requireProfile(identity);
        Experience e=experiences.findByIdAndStudentId(id,p.getId()).orElseThrow(() -> new NoSuchElementException("Experience "+id+" not found"));
        e.setType(r.type());e.setTitle(r.title());e.setDescription(r.description());e.setUrl(r.url());e.setStartDate(r.startDate());e.setEndDate(r.endDate());
        return toExperience(experiences.save(e));
    }
    @Transactional
    public void deleteExperience(JwtService.TokenIdentity identity,Long id){
        StudentProfile p=requireProfile(identity);
        Experience e=experiences.findByIdAndStudentId(id,p.getId()).orElseThrow(() -> new NoSuchElementException("Experience "+id+" not found"));
        experiences.delete(e);
    }
    private ExperienceResponse toExperience(Experience e){return new ExperienceResponse(e.getId(),e.getType(),e.getTitle(),e.getDescription(),e.getUrl(),e.getStartDate(),e.getEndDate());}
    @Transactional(readOnly=true)
    public DashboardResponse dashboard(JwtService.TokenIdentity identity){
        ProfileResponse p=profile(identity);
        return new DashboardResponse(p.profileCompletion(),p.isPlaced(),Map.of("APPLIED",0L,"SHORTLISTED",0L,"SELECTED",0L),0,List.of(),List.of());
    }
}
