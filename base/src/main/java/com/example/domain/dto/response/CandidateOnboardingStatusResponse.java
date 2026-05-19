package com.example.domain.dto.response;

public class CandidateOnboardingStatusResponse {

    public Boolean hasJobPreference;
    public Boolean requiredPreference;

    public CandidateOnboardingStatusResponse() {
    }

    public CandidateOnboardingStatusResponse(Boolean hasJobPreference, Boolean requiredPreference) {
        this.hasJobPreference = hasJobPreference;
        this.requiredPreference = requiredPreference;
    }
}
