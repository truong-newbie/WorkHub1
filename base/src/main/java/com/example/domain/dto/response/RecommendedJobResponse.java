package com.example.domain.dto.response;

import com.example.constant.EmploymentType;
import com.example.constant.WorkMode;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RecommendedJobResponse {

    public Long jobId;
    public String title;
    public String companyName;
    public String location;
    public BigDecimal salaryMin;
    public BigDecimal salaryMax;
    public Integer experienceYears;
    public WorkMode workMode;
    public EmploymentType employmentType;
    public Double matchScore;
    public List<SkillResponse> matchedSkills;
    public List<SkillResponse> missingSkills;
    public List<String> matchReasonCodes;
    public Instant createdDate;
}
