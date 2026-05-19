package com.example.domain.dto.response;

import com.example.constant.CandidateLevel;
import com.example.constant.EmploymentType;
import com.example.constant.WorkMode;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CandidateJobPreferenceResponse {

    public Long id;
    public Long candidateId;
    public String desiredJobTitle;
    public String preferredLocation;
    public WorkMode workMode;
    public EmploymentType employmentType;
    public CandidateLevel candidateLevel;
    public Integer experienceYears;
    public BigDecimal expectedSalaryMin;
    public BigDecimal expectedSalaryMax;
    public List<SkillResponse> skills;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
