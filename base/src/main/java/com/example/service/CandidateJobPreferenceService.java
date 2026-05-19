package com.example.service;

import com.example.constant.ErrorCode;
import com.example.domain.dto.request.CandidateJobPreferenceCreateRequest;
import com.example.domain.dto.request.CandidateJobPreferenceUpdateRequest;
import com.example.domain.dto.response.CandidateJobPreferenceResponse;
import com.example.domain.dto.response.CandidateOnboardingStatusResponse;
import com.example.domain.entity.CandidateJobPreference;
import com.example.domain.entity.Skill;
import com.example.domain.entity.User;
import com.example.exception.AppException;
import com.example.mapper.CandidateJobPreferenceMapper;
import com.example.repository.CandidateJobPreferenceRepository;
import com.example.repository.SkillRepository;
import com.example.repository.UserRepository;
import com.example.security.SecurityContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class CandidateJobPreferenceService {

    @Inject
    CandidateJobPreferenceRepository preferenceRepository;

    @Inject
    UserRepository userRepository;

    @Inject
    SkillRepository skillRepository;

    @Inject
    CandidateJobPreferenceMapper preferenceMapper;

    @Inject
    SecurityContext securityContext;

    public CandidateOnboardingStatusResponse getOnboardingStatus() {
        Long currentUserId = requireCandidateUserId();
        boolean exists = preferenceRepository.existsByCandidateId(currentUserId);
        return new CandidateOnboardingStatusResponse(exists, !exists);
    }

    @Transactional
    public CandidateJobPreferenceResponse createPreference(CandidateJobPreferenceCreateRequest request) {
        Long currentUserId = requireCandidateUserId();
        if (preferenceRepository.existsByCandidateId(currentUserId)) {
            throw new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_ALREADY_EXISTS.code,
                    ErrorCode.CANDIDATE_JOB_PREFERENCE_ALREADY_EXISTS.message);
        }

        validateSalaryRange(request.expectedSalaryMin, request.expectedSalaryMax);
        Set<Skill> skills = resolveSkills(request.skillIds);
        User candidate = userRepository.findActiveById(currentUserId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND.code, ErrorCode.USER_NOT_FOUND.message));

        CandidateJobPreference preference = preferenceMapper.toEntity(request);
        preference.candidate = candidate;
        preference.skills = skills;
        preference.createdBy = currentUserId;
        preference.updatedBy = currentUserId;

        preferenceRepository.persist(preference);
        preferenceRepository.flush();
        return preferenceMapper.toResponse(preference);
    }

    @Transactional
    public CandidateJobPreferenceResponse updatePreference(CandidateJobPreferenceUpdateRequest request) {
        Long currentUserId = requireCandidateUserId();
        CandidateJobPreference preference = preferenceRepository.findByCandidateId(currentUserId)
                .orElseThrow(() -> new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_NOT_FOUND.code,
                        ErrorCode.CANDIDATE_JOB_PREFERENCE_NOT_FOUND.message));

        validateSalaryRange(request.expectedSalaryMin, request.expectedSalaryMax);
        Set<Skill> skills = resolveSkills(request.skillIds);

        preferenceMapper.updateEntityFromRequest(request, preference);
        preference.skills = skills;
        preference.updatedBy = currentUserId;
        preferenceRepository.persist(preference);

        return preferenceMapper.toResponse(preference);
    }

    public CandidateJobPreferenceResponse getMyPreference() {
        Long currentUserId = requireCandidateUserId();
        CandidateJobPreference preference = preferenceRepository.findByCandidateId(currentUserId)
                .orElseThrow(() -> new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_NOT_FOUND.code,
                        ErrorCode.CANDIDATE_JOB_PREFERENCE_NOT_FOUND.message));
        return preferenceMapper.toResponse(preference);
    }

    private Long requireCandidateUserId() {
        Long currentUserId = securityContext.getCurrentUserId();
        if (currentUserId == null || !securityContext.hasRole("ROLE_CANDIDATE")) {
            throw new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_ACCESS_DENIED.code,
                    ErrorCode.CANDIDATE_JOB_PREFERENCE_ACCESS_DENIED.message);
        }
        return currentUserId;
    }

    private Set<Skill> resolveSkills(Set<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            throw new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_SKILL_NOT_FOUND.code,
                    ErrorCode.CANDIDATE_JOB_PREFERENCE_SKILL_NOT_FOUND.message);
        }

        List<Skill> skills = skillRepository.find("id IN ?1 AND deleted = false", skillIds).list();
        if (skills.size() != skillIds.size()) {
            throw new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_SKILL_NOT_FOUND.code,
                    ErrorCode.CANDIDATE_JOB_PREFERENCE_SKILL_NOT_FOUND.message);
        }
        return new HashSet<>(skills);
    }

    private void validateSalaryRange(java.math.BigDecimal min, java.math.BigDecimal max) {
        if (min != null && max != null && max.compareTo(min) < 0) {
            throw new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_INVALID_SALARY_RANGE.code,
                    ErrorCode.CANDIDATE_JOB_PREFERENCE_INVALID_SALARY_RANGE.message);
        }
    }
}
