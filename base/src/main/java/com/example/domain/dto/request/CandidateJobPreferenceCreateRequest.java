package com.example.domain.dto.request;

import com.example.constant.CandidateLevel;
import com.example.constant.EmploymentType;
import com.example.constant.WorkMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Set;

public class CandidateJobPreferenceCreateRequest {

    @NotBlank(message = "{invalid.general.required}")
    public String desiredJobTitle;

    @NotBlank(message = "{invalid.general.required}")
    public String preferredLocation;

    @NotNull(message = "{invalid.general.required}")
    public WorkMode workMode;

    @NotNull(message = "{invalid.general.required}")
    public EmploymentType employmentType;

    @NotNull(message = "{invalid.general.required}")
    public CandidateLevel candidateLevel;

    @Min(value = 0, message = "{invalid.general}")
    public Integer experienceYears;

    @DecimalMin(value = "0.0", message = "{invalid.general}")
    public BigDecimal expectedSalaryMin;

    @DecimalMin(value = "0.0", message = "{invalid.general}")
    public BigDecimal expectedSalaryMax;

    @NotEmpty(message = "{invalid.general.required}")
    public Set<Long> skillIds;
}
