package com.example.service;

import com.example.constant.ErrorCode;
import com.example.domain.dto.response.RecommendedJobResponse;
import com.example.domain.dto.response.SkillResponse;
import com.example.domain.entity.CandidateJobPreference;
import com.example.domain.entity.Job;
import com.example.domain.entity.Skill;
import com.example.exception.AppException;
import com.example.mapper.CandidateJobPreferenceMapper;
import com.example.pagination.PageRequest;
import com.example.pagination.PageResponse;
import com.example.pagination.PagingMeta;
import com.example.repository.CandidateJobPreferenceRepository;
import com.example.repository.JobRepository;
import com.example.repository.ResumeRepository;
import com.example.security.SecurityContext;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@ApplicationScoped
public class JobRecommendationService {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    @Inject
    JobRepository jobRepository;

    @Inject
    ResumeRepository resumeRepository;

    @Inject
    CandidateJobPreferenceRepository preferenceRepository;

    @Inject
    CandidateJobPreferenceMapper preferenceMapper;

    @Inject
    SecurityContext securityContext;

    public PageResponse<RecommendedJobResponse> getLatestJobs(PageRequest pageRequest) {
        Sort sort = Sort.by(safeJobSortField(pageRequest.getSortBy()),
                pageRequest.isAscending() ? Sort.Direction.Ascending : Sort.Direction.Descending);
        List<Job> jobs = jobRepository.findOpenJobs(sort, pageRequest.getOffset(), pageRequest.getSize());
        long total = jobRepository.countOpenJobs();

        List<RecommendedJobResponse> items = jobs.stream()
                .map(job -> toLatestJobResponse(job))
                .toList();

        return PageResponse.of(buildMeta(total, pageRequest), items);
    }

    public PageResponse<RecommendedJobResponse> getRecommendedJobs(PageRequest pageRequest) {
        Long currentUserId = requireCandidateUserId();
        CandidateJobPreference preference = preferenceRepository.findByCandidateId(currentUserId)
                .orElseThrow(() -> new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_REQUIRED.code,
                        ErrorCode.CANDIDATE_JOB_PREFERENCE_REQUIRED.message));

        List<RecommendedJobResponse> recommendedJobs = jobRepository.findOpenJobs(Sort.by("createdAt", Sort.Direction.Descending))
                .stream()
                .filter(job -> !resumeRepository.existsByUserIdAndJobId(currentUserId, job.id))
                .map(job -> buildRecommendation(job, preference))
                .sorted(Comparator.comparing((RecommendedJobResponse response) -> response.matchScore).reversed()
                        .thenComparing(response -> response.createdDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        int total = recommendedJobs.size();
        int fromIndex = Math.min(pageRequest.getOffset(), total);
        int toIndex = Math.min(fromIndex + pageRequest.getSize(), total);

        return PageResponse.of(buildMeta(total, pageRequest), recommendedJobs.subList(fromIndex, toIndex));
    }

    private RecommendedJobResponse buildRecommendation(Job job, CandidateJobPreference preference) {
        MatchSkillResult skillResult = calculateSkillResult(job, preference);
        double titleScore = calculateTitleScore(job.name, preference.desiredJobTitle);
        double locationScore = calculateLocationScore(job.location, preference.preferredLocation);
        double experienceScore = calculateExperienceScore(job.level, preference.experienceYears);
        double salaryScore = calculateSalaryScore(job.salary, preference.expectedSalaryMin, preference.expectedSalaryMax);

        double matchScore = round(
                skillResult.score * 0.4
                        + titleScore * 0.2
                        + locationScore * 0.15
                        + experienceScore * 0.15
                        + salaryScore * 0.1
        );

        RecommendedJobResponse response = baseJobResponse(job);
        response.matchScore = matchScore;
        response.matchedSkills = skillResult.matchedSkills;
        response.missingSkills = skillResult.missingSkills;
        response.matchReasonCodes = buildReasonCodes(skillResult, titleScore, locationScore, experienceScore, salaryScore);
        return response;
    }

    private RecommendedJobResponse toLatestJobResponse(Job job) {
        RecommendedJobResponse response = baseJobResponse(job);
        response.matchScore = null;
        response.matchedSkills = null;
        response.missingSkills = null;
        response.matchReasonCodes = null;
        return response;
    }

    private RecommendedJobResponse baseJobResponse(Job job) {
        RecommendedJobResponse response = new RecommendedJobResponse();
        response.jobId = job.id;
        response.title = job.name;
        response.companyName = job.company != null ? job.company.name : null;
        response.location = job.location;
        response.salaryMin = BigDecimal.valueOf(job.salary);
        response.salaryMax = BigDecimal.valueOf(job.salary);
        response.experienceYears = levelToYears(job.level);
        response.createdDate = job.createdAt;
        return response;
    }

    private MatchSkillResult calculateSkillResult(Job job, CandidateJobPreference preference) {
        List<Skill> jobSkills = job.skills == null ? List.of() : job.skills;
        Set<Long> candidateSkillIds = new HashSet<>();
        if (preference.skills != null) {
            for (Skill skill : preference.skills) {
                candidateSkillIds.add(skill.id);
            }
        }

        List<SkillResponse> matched = new ArrayList<>();
        List<SkillResponse> missing = new ArrayList<>();
        for (Skill skill : jobSkills) {
            if (candidateSkillIds.contains(skill.id)) {
                matched.add(preferenceMapper.toSkillResponse(skill));
            } else {
                missing.add(preferenceMapper.toSkillResponse(skill));
            }
        }

        double score = jobSkills.isEmpty() ? 0 : ((double) matched.size() / jobSkills.size()) * 100;
        return new MatchSkillResult(score, matched, missing);
    }

    private double calculateTitleScore(String jobTitle, String desiredTitle) {
        String job = normalize(jobTitle);
        String desired = normalize(desiredTitle);
        if (job.isBlank() || desired.isBlank()) {
            return 0;
        }
        if (job.contains(desired) || desired.contains(job)) {
            return 100;
        }

        Set<String> jobWords = Set.of(job.split("\\s+"));
        for (String word : desired.split("\\s+")) {
            if (word.length() > 1 && jobWords.contains(word)) {
                return 60;
            }
        }
        return 0;
    }

    private double calculateLocationScore(String jobLocation, String preferredLocation) {
        String job = normalize(jobLocation);
        String preferred = normalize(preferredLocation);
        if (job.isBlank() || preferred.isBlank()) {
            return 0;
        }
        if (job.equals(preferred)) {
            return 100;
        }
        if ("remote".equals(preferred) && job.contains("remote")) {
            return 100;
        }
        if (job.contains(preferred) || preferred.contains(job)) {
            return 80;
        }
        return 0;
    }

    private double calculateExperienceScore(com.example.constant.LevelEnum jobLevel, Integer candidateYears) {
        if (jobLevel == null) {
            return 70;
        }

        Integer requiredYears = levelToYears(jobLevel);
        if (requiredYears == null) {
            return 70;
        }

        int years = candidateYears == null ? 0 : candidateYears;
        if (years >= requiredYears) {
            return 100;
        }
        int missingYears = requiredYears - years;
        if (missingYears == 1) {
            return 70;
        }
        if (missingYears == 2) {
            return 40;
        }
        return 0;
    }

    private double calculateSalaryScore(double jobSalary, BigDecimal expectedMin, BigDecimal expectedMax) {
        if (expectedMin == null || expectedMax == null) {
            return 50;
        }

        BigDecimal salary = BigDecimal.valueOf(jobSalary);
        if (salary.compareTo(expectedMin) >= 0 && salary.compareTo(expectedMax) <= 0) {
            return 100;
        }
        if (salary.compareTo(expectedMin) < 0) {
            return 30;
        }
        if (salary.compareTo(expectedMax) > 0) {
            return 70;
        }
        return 50;
    }

    private List<String> buildReasonCodes(MatchSkillResult skillResult, double titleScore, double locationScore,
                                          double experienceScore, double salaryScore) {
        List<String> reasons = new ArrayList<>();
        if (!skillResult.matchedSkills.isEmpty()) {
            reasons.add("MATCHED_SKILLS");
        }
        if (titleScore > 0) {
            reasons.add("MATCHED_TITLE");
        }
        if (locationScore > 0) {
            reasons.add("MATCHED_LOCATION");
        }
        if (experienceScore >= 70) {
            reasons.add("MATCHED_EXPERIENCE");
        }
        if (salaryScore >= 70) {
            reasons.add("MATCHED_SALARY");
        }
        return reasons;
    }

    private Long requireCandidateUserId() {
        Long currentUserId = securityContext.getCurrentUserId();
        if (currentUserId == null || !securityContext.hasRole("ROLE_CANDIDATE")) {
            throw new AppException(ErrorCode.CANDIDATE_JOB_PREFERENCE_ACCESS_DENIED.code,
                    ErrorCode.CANDIDATE_JOB_PREFERENCE_ACCESS_DENIED.message);
        }
        return currentUserId;
    }

    private PagingMeta buildMeta(long total, PageRequest pageRequest) {
        return new PagingMeta(
                total,
                (int) Math.ceil((double) total / pageRequest.getSize()),
                pageRequest.getPage(),
                pageRequest.getSize(),
                pageRequest.getSortBy(),
                pageRequest.getDirection()
        );
    }

    private String safeJobSortField(String sortBy) {
        if (sortBy == null) {
            return "createdAt";
        }
        String normalized = sortBy.toLowerCase(Locale.ROOT);
        if (normalized.equals("id")) return "id";
        if (normalized.equals("title") || normalized.equals("name")) return "name";
        if (normalized.equals("location")) return "location";
        if (normalized.equals("salary")) return "salary";
        if (normalized.equals("createddate") || normalized.equals("createdat") || normalized.equals("created_at")) {
            return "createdAt";
        }
        return "createdAt";
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        String normalized = Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return DIACRITICS.matcher(normalized).replaceAll("");
    }

    private Integer levelToYears(com.example.constant.LevelEnum level) {
        if (level == null) {
            return null;
        }
        return switch (level) {
            case INTERN -> 0;
            case FRESHER -> 1;
            case JUNIOR -> 2;
            case MIDDLE -> 4;
            case SENIOR -> 5;
        };
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private record MatchSkillResult(double score, List<SkillResponse> matchedSkills, List<SkillResponse> missingSkills) {
    }
}
