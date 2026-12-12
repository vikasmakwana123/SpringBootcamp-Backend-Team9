package com.vikasmakwana.studentplacementportal.student.dto;

import com.vikasmakwana.studentplacementportal.student.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class StudentDtos {
 private StudentDtos(){}
 public record UpdateProfileRequest(String fullName,String rollNumber,String phone,String branch,
   BigDecimal cgpa,BigDecimal tenthPct,BigDecimal twelfthPct,Integer backlogs,Integer gradYear,
   String github,String linkedin,String about){}
 public record ProfileResponse(Long id,String email,String fullName,String rollNumber,String phone,String branch,
   BigDecimal cgpa,BigDecimal tenthPct,BigDecimal twelfthPct,Integer backlogs,Integer gradYear,
   String github,String linkedin,String about,String resumeUrl,boolean isPlaced,int profileCompletion){}
 public record SkillResponse(Long skillId,String name,String category){}
 public record StudentSkillResponse(Long skillId,String name,String category,SkillLevel level){}
 public record AddSkillRequest(@NotNull Long skillId,@NotNull SkillLevel level){}
 public record UpdateSkillRequest(@NotNull SkillLevel level){}
 public record ExperienceRequest(@NotNull ExperienceType type,@NotBlank String title,String description,
   String url,LocalDate startDate,LocalDate endDate){}
 public record ExperienceResponse(Long id,ExperienceType type,String title,String description,String url,
   LocalDate startDate,LocalDate endDate){}
 public record ResumeUploadResponse(String resumeUrl,String fileName){}
 public record DashboardResponse(int profileCompletion,boolean isPlaced,Map<String,Long> applicationCounts,
   long eligibleJobCount,List<?> topMatches,List<?> upcomingInterviews){}
 public record SkillGapResponse(List<StudentSkillResponse> skills){}
}
