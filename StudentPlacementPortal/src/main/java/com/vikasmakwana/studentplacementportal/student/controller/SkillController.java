package com.vikasmakwana.studentplacementportal.student.controller;

import com.vikasmakwana.studentplacementportal.student.dto.StudentDtos.SkillResponse;
import com.vikasmakwana.studentplacementportal.student.repository.SkillRepository;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skills")
public class SkillController {
    private final SkillRepository skills;
    public SkillController(SkillRepository skills){this.skills=skills;}

    @GetMapping
    public Page<SkillResponse> list(@RequestParam(required=false) String keyword,
                                    @RequestParam(required=false) String category,
                                    @RequestParam(defaultValue="0") int page,
                                    @RequestParam(defaultValue="10") int size){
        Pageable pageable=PageRequest.of(page,size,Sort.by("name").ascending());
        Page<com.vikasmakwana.studentplacementportal.student.entity.Skill> result =
                (keyword==null||keyword.isBlank()) ? skills.findAll(pageable) : skills.findByNameContainingIgnoreCase(keyword,pageable);
        return result.map(s -> new SkillResponse(s.getId(),s.getName(),s.getCategory()));
    }
}
