package com.example.resource;

import com.example.base.BaseResponse;
import com.example.constant.RecruiterRequestStatus;
import com.example.constant.RecruiterRequestType;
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

@Path("/api/v1/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AdminResource {

    private static final Logger log = Logger.getLogger(AdminResource.class);

    @Inject
    RecruiterRequestService recruiterRequestService;

    @Inject
    SecurityContext securityContext;

    @GET
    @Path("/dashboard")
    @RolesAllowed("ROLE_ADMIN")
    public Response getDashboard() {
        log.info("Admin dashboard accessed");
        return Response.ok(BaseResponse.success("Welcome to Admin Dashboard", 200, "/api/v1/admin/dashboard"))
                .build();
    }

    @GET
    @Path("/users")
    @RolesAllowed("ROLE_ADMIN")
    public Response getAllUsers() {
        log.info("Admin getting all users");
        return Response.ok(BaseResponse.success("List of all users", 200, "/api/v1/admin/users"))
                .build();
    }

    @GET
    @Path("/recruiter-requests")
    @RolesAllowed("ROLE_ADMIN")
    public Response getRecruiterRequests(
            @QueryParam("status") RecruiterRequestStatus status,
            @QueryParam("type") RecruiterRequestType type,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        PageRequest pageRequest = new PageRequest();
        pageRequest.setPage(page);
        pageRequest.setSize(size);
        pageRequest.setSortBy("createdDate");
        pageRequest.setDirection("DESC");

        PageResponse<RecruiterRequestResponse> response = recruiterRequestService.getAll(status, type, pageRequest);
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/admin/recruiter-requests"))
                .build();
    }

    @GET
    @Path("/recruiter-requests/{id}")
    @RolesAllowed("ROLE_ADMIN")
    public Response getRecruiterRequestDetail(@PathParam("id") Long id) {
        RecruiterRequestResponse response = recruiterRequestService.getById(id);
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/admin/recruiter-requests/" + id))
                .build();
    }

    @PUT
    @Path("/recruiter-requests/{id}/approve")
    @RolesAllowed("ROLE_ADMIN")
    public Response approveRecruiterRequest(@PathParam("id") Long id) {
        RecruiterRequestResponse response = recruiterRequestService.approveAsAdmin(id, securityContext.getCurrentUserId());
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/admin/recruiter-requests/" + id + "/approve"))
                .build();
    }

    @PUT
    @Path("/recruiter-requests/{id}/reject")
    @RolesAllowed("ROLE_ADMIN")
    public Response rejectRecruiterRequest(@PathParam("id") Long id,
                                           @Valid RecruiterRequestRejectRequest request) {
        RecruiterRequestResponse response = recruiterRequestService.rejectAsAdmin(
                id, request, securityContext.getCurrentUserId());
        return Response.ok(BaseResponse.success(response, 200, "/api/v1/admin/recruiter-requests/" + id + "/reject"))
                .build();
    }
}
