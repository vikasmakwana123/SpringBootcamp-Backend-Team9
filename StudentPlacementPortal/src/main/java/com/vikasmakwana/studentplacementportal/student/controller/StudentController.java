package com.vikasmakwana.studentplacementportal.student.controller;

import com.vikasmakwana.studentplacementportal.auth.service.JwtService;
import com.vikasmakwana.studentplacementportal.student.dto.StudentDtos.*;
import com.vikasmakwana.studentplacementportal.student.entity.StudentProfile;
import com.vikasmakwana.studentplacementportal.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {
 private final StudentService service;
 public StudentController(StudentService service){this.service=service;}

 @GetMapping("/dashboard") public DashboardResponse dashboard(@AuthenticationPrincipal JwtService.TokenIdentity user){return service.dashboard(user);}
 @GetMapping("/profile") public ProfileResponse profile(@AuthenticationPrincipal JwtService.TokenIdentity user){return service.profile(user);}
 @PutMapping("/profile") public ProfileResponse update(@AuthenticationPrincipal JwtService.TokenIdentity user,@RequestBody UpdateProfileRequest r){return service.updateProfile(user,r);}
 @PostMapping("/resume") public ResumeUploadResponse upload(@AuthenticationPrincipal JwtService.TokenIdentity user,@RequestParam("file") MultipartFile file)throws IOException{return service.uploadResume(user,file);}
 @GetMapping("/resume")
 public ResponseEntity<ByteArrayResource> download(@AuthenticationPrincipal JwtService.TokenIdentity user){
   StudentProfile p=service.resumeProfile(user);
   if(p.getResumeData()==null)return ResponseEntity.notFound().build();
   return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+p.getResumeFileName()+"\"").body(new ByteArrayResource(p.getResumeData()));
 }
 @GetMapping("/skills") public List<StudentSkillResponse> skills(@AuthenticationPrincipal JwtService.TokenIdentity user){return service.skills(user);}
 @PostMapping("/skills") @ResponseStatus(HttpStatus.CREATED) public StudentSkillResponse addSkill(@AuthenticationPrincipal JwtService.TokenIdentity user,@Valid @RequestBody AddSkillRequest r){return service.addSkill(user,r);}
 @PutMapping("/skills/{skillId}") public StudentSkillResponse updateSkill(@AuthenticationPrincipal JwtService.TokenIdentity user,@PathVariable Long skillId,@Valid @RequestBody UpdateSkillRequest r){return service.updateSkill(user,skillId,r);}
 @DeleteMapping("/skills/{skillId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteSkill(@AuthenticationPrincipal JwtService.TokenIdentity user,@PathVariable Long skillId){service.deleteSkill(user,skillId);}
 @GetMapping("/experiences") public List<ExperienceResponse> experiences(@AuthenticationPrincipal JwtService.TokenIdentity user){return service.experiences(user);}
 @PostMapping("/experiences") @ResponseStatus(HttpStatus.CREATED) public ExperienceResponse addExperience(@AuthenticationPrincipal JwtService.TokenIdentity user,@Valid @RequestBody ExperienceRequest r){return service.addExperience(user,r);}
 @PutMapping("/experiences/{id}") public ExperienceResponse updateExperience(@AuthenticationPrincipal JwtService.TokenIdentity user,@PathVariable Long id,@Valid @RequestBody ExperienceRequest r){return service.updateExperience(user,id,r);}
 @DeleteMapping("/experiences/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteExperience(@AuthenticationPrincipal JwtService.TokenIdentity user,@PathVariable Long id){service.deleteExperience(user,id);}
}
