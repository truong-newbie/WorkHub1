package com.example.resource;

import com.example.base.BaseResponse;
import com.example.domain.dto.request.CandidateJobPreferenceCreateRequest;
import com.example.domain.dto.request.CandidateJobPreferenceUpdateRequest;
import com.example.domain.dto.request.RecruiterRequestCreateRequest;
import com.example.domain.dto.response.CandidateJobPreferenceResponse;
import com.example.domain.dto.response.CandidateOnboardingStatusResponse;
import com.example.domain.dto.response.RecommendedJobResponse;
import com.example.domain.dto.response.RecruiterRequestResponse;
import com.example.pagination.PageRequest;
import com.example.pagination.PageResponse;
import com.example.security.SecurityContext;
import com.example.service.CandidateJobPreferenceService;
import com.example.service.JobRecommendationService;
import com.example.service.RecruiterRequestService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

/**
 * Sample Candidate API - only ROLE_CANDIDATE can access
 */
@Path("/api/v1/candidate")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CandidateResource {

    private static final Logger log = Logger.getLogger(CandidateResource.class);

    @Inject
    SecurityContext securityContext;

    @Inject
    CandidateJobPreferenceService candidateJobPreferenceService;

    @Inject
    JobRecommendationService jobRecommendationService;

    @Inject
    RecruiterRequestService recruiterRequestService;

    @GET
    @Path("/profile")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response getMyProfile() {
        log.info("Candidate accessing profile: " + securityContext.getCurrentUserEmail());
        return Response.ok(BaseResponse.success("Candidate profile data", 200, "/api/v1/candidate/profile"))
                .build();
    }

    @GET
    @Path("/jobs")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response getAvailableJobs() {
        log.info("Candidate accessing available jobs");
        return Response.ok(BaseResponse.success("List of available jobs", 200, "/api/v1/candidate/jobs"))
                .build();
    }

    @GET
    @Path("/onboarding-status")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response getOnboardingStatus() {
        CandidateOnboardingStatusResponse response = candidateJobPreferenceService.getOnboardingStatus();
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/candidate/onboarding-status"))
                .build();
    }

    @POST
    @Path("/job-preference")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response createJobPreference(@Valid CandidateJobPreferenceCreateRequest request) {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.createPreference(request);
        return Response.status(Response.Status.CREATED)
                .entity(BaseResponse.success(response, 201, "/api/v1/candidate/job-preference"))
                .build();
    }

    @GET
    @Path("/job-preference")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response getMyJobPreference() {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.getMyPreference();
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/candidate/job-preference"))
                .build();
    }

    @PUT
    @Path("/job-preference")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response updateJobPreference(@Valid CandidateJobPreferenceUpdateRequest request) {
        CandidateJobPreferenceResponse response = candidateJobPreferenceService.updatePreference(request);
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/candidate/job-preference"))
                .build();
    }

    @GET
    @Path("/jobs/recommended")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response getRecommendedJobs(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        PageRequest pageRequest = new PageRequest();
        pageRequest.setPage(page);
        pageRequest.setSize(size);
        pageRequest.setSortBy("matchScore");
        pageRequest.setDirection("DESC");

        PageResponse<RecommendedJobResponse> response = jobRecommendationService.getRecommendedJobs(pageRequest);
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/candidate/jobs/recommended"))
                .build();
    }

    @POST
    @Path("/recruiter-requests")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response createRecruiterRequest(@Valid RecruiterRequestCreateRequest request) {
        RecruiterRequestResponse response = recruiterRequestService.create(request, securityContext.getCurrentUserId());
        return Response.status(Response.Status.CREATED)
                .entity(BaseResponse.success(response, 201, "/api/v1/candidate/recruiter-requests"))
                .build();
    }

    @GET
    @Path("/recruiter-requests/me")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response getMyRecruiterRequest() {
        RecruiterRequestResponse response = recruiterRequestService.getMyLatest(securityContext.getCurrentUserId());
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/candidate/recruiter-requests/me"))
                .build();
    }

    @GET
    @Path("/recruiter-requests/status")
    @RolesAllowed("ROLE_CANDIDATE")
    public Response getMyRecruiterRequestStatus() {
        RecruiterRequestResponse response = recruiterRequestService.getMyLatest(securityContext.getCurrentUserId());
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/candidate/recruiter-requests/status"))
                .build();
    }
}
