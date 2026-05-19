package com.example.resource;

import com.example.base.BaseResponse;
import com.example.domain.dto.request.RecruiterRequestRejectRequest;
import com.example.domain.dto.response.RecruiterRequestResponse;
import com.example.pagination.PageRequest;
import com.example.pagination.PageResponse;
import com.example.security.SecurityContext;
import com.example.service.RecruiterRequestService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

@Path("/api/v1/recruiter")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RecruiterResource {

    private static final Logger log = Logger.getLogger(RecruiterResource.class);

    @Inject
    RecruiterRequestService recruiterRequestService;

    @Inject
    SecurityContext securityContext;

    @GET
    @Path("/jobs")
    @RolesAllowed("ROLE_RECRUITER")
    public Response getMyJobs() {
        log.info("Recruiter accessing jobs");
        return Response.ok(BaseResponse.success("List of recruiter's jobs", 200, "/api/v1/recruiter/jobs"))
                .build();
    }

    @GET
    @Path("/candidates")
    @RolesAllowed("ROLE_RECRUITER")
    public Response getCandidates() {
        log.info("Recruiter accessing candidates");
        return Response.ok(BaseResponse.success("List of candidates", 200, "/api/v1/recruiter/candidates"))
                .build();
    }

    @GET
    @Path("/company/recruiter-requests")
    @RolesAllowed("ROLE_RECRUITER")
    public Response getCompanyRecruiterRequests(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        PageRequest pageRequest = new PageRequest();
        pageRequest.setPage(page);
        pageRequest.setSize(size);
        pageRequest.setSortBy("createdDate");
        pageRequest.setDirection("DESC");

        PageResponse<RecruiterRequestResponse> response = recruiterRequestService.getCompanyRequests(
                securityContext.getCurrentUserId(), pageRequest);
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/recruiter/company/recruiter-requests"))
                .build();
    }

    @PUT
    @Path("/recruiter-requests/{id}/approve")
    @RolesAllowed("ROLE_RECRUITER")
    public Response approveJoinCompanyRequest(@PathParam("id") Long id) {
        RecruiterRequestResponse response = recruiterRequestService.approveAsOwner(
                id, securityContext.getCurrentUserId());
        return Response.ok(BaseResponse.success(response, 200,
                        "/api/v1/recruiter/recruiter-requests/" + id + "/approve"))
                .build();
    }

    @PUT
    @Path("/recruiter-requests/{id}/reject")
    @RolesAllowed("ROLE_RECRUITER")
    public Response rejectJoinCompanyRequest(@PathParam("id") Long id,
                                             @Valid RecruiterRequestRejectRequest request) {
        RecruiterRequestResponse response = recruiterRequestService.rejectAsOwner(
                id, request, securityContext.getCurrentUserId());
        return Response.ok(BaseResponse.success(response, 200,
                        "/api/v1/recruiter/recruiter-requests/" + id + "/reject"))
                .build();
    }
}
