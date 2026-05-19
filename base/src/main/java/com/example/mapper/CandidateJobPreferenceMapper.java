package com.example.mapper;

import com.example.domain.dto.request.CandidateJobPreferenceCreateRequest;
import com.example.domain.dto.request.CandidateJobPreferenceUpdateRequest;
import com.example.domain.dto.response.CandidateJobPreferenceResponse;
import com.example.domain.dto.response.SkillResponse;
import com.example.domain.entity.CandidateJobPreference;
import com.example.domain.entity.Skill;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CandidateJobPreferenceMapper {

    public CandidateJobPreference toEntity(CandidateJobPreferenceCreateRequest request) {
        if (request == null) {
            return null;
        }

        CandidateJobPreference entity = new CandidateJobPreference();
        entity.desiredJobTitle = request.desiredJobTitle;
        entity.preferredLocation = request.preferredLocation;
        entity.workMode = request.workMode;
        entity.employmentType = request.employmentType;
        entity.candidateLevel = request.candidateLevel;
        entity.experienceYears = request.experienceYears;
        entity.expectedSalaryMin = request.expectedSalaryMin;
        entity.expectedSalaryMax = request.expectedSalaryMax;
        return entity;
    }

    public CandidateJobPreferenceResponse toResponse(CandidateJobPreference entity) {
        if (entity == null) {
            return null;
        }

        CandidateJobPreferenceResponse response = new CandidateJobPreferenceResponse();
        response.id = entity.id;
        response.candidateId = entity.candidate != null ? entity.candidate.id : null;
        response.desiredJobTitle = entity.desiredJobTitle;
        response.preferredLocation = entity.preferredLocation;
        response.workMode = entity.workMode;
        response.employmentType = entity.employmentType;
        response.candidateLevel = entity.candidateLevel;
        response.experienceYears = entity.experienceYears;
        response.expectedSalaryMin = entity.expectedSalaryMin;
        response.expectedSalaryMax = entity.expectedSalaryMax;
        response.createdAt = entity.createdAt;
        response.updatedAt = entity.updatedAt;
        response.skills = entity.skills == null ? List.of() : entity.skills.stream()
                .map(this::toSkillResponse)
                .toList();
        return response;
    }

    public void updateEntityFromRequest(CandidateJobPreferenceUpdateRequest request, CandidateJobPreference entity) {
        if (request == null || entity == null) {
            return;
        }

        entity.desiredJobTitle = request.desiredJobTitle;
        entity.preferredLocation = request.preferredLocation;
        entity.workMode = request.workMode;
        entity.employmentType = request.employmentType;
        entity.candidateLevel = request.candidateLevel;
        entity.experienceYears = request.experienceYears;
        entity.expectedSalaryMin = request.expectedSalaryMin;
        entity.expectedSalaryMax = request.expectedSalaryMax;
    }

    public SkillResponse toSkillResponse(Skill skill) {
        if (skill == null) {
            return null;
        }

        SkillResponse response = new SkillResponse();
        response.id = skill.id;
        response.name = skill.name;
        response.level = skill.level;
        response.deleted = skill.deleted;
        response.createdAt = skill.createdAt;
        response.updatedAt = skill.updatedAt;
        response.createdBy = skill.createdBy;
        response.updatedBy = skill.updatedBy;
        return response;
    }
}
