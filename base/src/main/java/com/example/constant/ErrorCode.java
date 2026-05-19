package com.example.constant;

public enum ErrorCode {

    USER_NOT_FOUND(1001, "User not found"),
    INVALID_INPUT(1002, "Invalid input"),
    UNAUTHORIZED(1003, "Unauthorized - Invalid credentials"),
    FORBIDDEN(1004, "Forbidden - Access denied"),
    INTERNAL_ERROR(9999, "Internal server error"),

    // Auth specific
    EMAIL_NOT_FOUND(2001, "Email not found"),
    INVALID_PASSWORD(2002, "Invalid password"),
    USERNAME_EXISTS(2003, "Username already exists"),
    EMAIL_EXISTS(2004, "Email already exists"),
    ROLE_NOT_FOUND(2005, "Role not found"),
    TOKEN_EXPIRED(2006, "Token expired"),
    TOKEN_INVALID(2007, "Token invalid"),
    TOKEN_BLACKLISTED(2008, "Token has been revoked"),
    SESSION_EXPIRED(2009, "Session expired"),
    ACCOUNT_DISABLED(2010, "Account is disabled"),
    ACCOUNT_LOCKED(2011, "Account is locked"),

    // Forgot Password specific
    OTP_EXPIRED(3001, "OTP has expired"),
    OTP_INVALID(3002, "Invalid OTP"),
    OTP_ALREADY_USED(3003, "OTP has already been used"),
    OTP_RATE_LIMITED(3004, "Please wait before requesting another OTP"),
    INVALID_REPEAT_PASSWORD(3005, "Passwords do not match"),
    EMAIL_NOT_FOUND_FOR_RESET(3006, "Email not found in our system"),

    // Company specific
    COMPANY_NOT_FOUND(4001, "Company not found"),
    COMPANY_ALREADY_EXISTS(4002, "Company with this name already exists"),

    // Skill specific
    SKILL_NOT_FOUND(5001, "Skill not found"),
    SKILL_ALREADY_EXISTS(5002, "Skill with this name already exists"),

    // Resume specific
    RESUME_NOT_FOUND(6001, "Resume not found"),
    RESUME_ALREADY_EXISTS(6002, "Resume already exists for this job"),
    RESUME_CANNOT_EDIT(6003, "Cannot edit resume with APPROVED status"),
    RESUME_ACCESS_DENIED(6004, "Access denied to this resume"),
    RESUME_INVALID_STATUS(6005, "Invalid status transition"),
    JOB_NOT_FOUND(6006, "Job not found"),
    USER_NOT_FOUND_FOR_RESUME(6007, "User not found"),

    // Job specific
    JOB_ALREADY_EXISTS(7001, "Job with this name already exists"),
    JOB_CLOSED(7002, "Cannot edit closed job"),
    JOB_INVALID_DATE(7003, "End date must be after start date"),
    JOB_ACCESS_DENIED(7004, "Access denied to this job"),
    COMPANY_NOT_FOUND_FOR_JOB(7005, "Company not found"),
    SKILL_NOT_FOUND_FOR_JOB(7006, "Skill not found"),
    JOB_CANNOT_REOPEN(7007, "Cannot reopen deleted job"),

    // Subscriber specific
    SUBSCRIBER_NOT_FOUND(8001, "Subscriber not found"),
    SUBSCRIBER_EMAIL_EXISTS(8002, "Email already subscribed"),
    SUBSCRIBER_DISABLED(8003, "Subscriber is disabled"),
    SKILL_NOT_FOUND_FOR_SUBSCRIBER(8004, "Skill not found"),
    SUBSCRIBER_CANNOT_SEND_EMAIL(8005, "Cannot send email to disabled subscriber"),

    // Candidate job preference specific
    CANDIDATE_JOB_PREFERENCE_ALREADY_EXISTS(9001, "Candidate job preference already exists"),
    CANDIDATE_JOB_PREFERENCE_NOT_FOUND(9002, "Candidate job preference not found"),
    CANDIDATE_JOB_PREFERENCE_REQUIRED(9003, "Candidate job preference is required"),
    CANDIDATE_JOB_PREFERENCE_INVALID_SALARY_RANGE(9004, "Expected salary max must be greater than or equal to salary min"),
    CANDIDATE_JOB_PREFERENCE_SKILL_NOT_FOUND(9005, "One or more skills were not found"),
    CANDIDATE_JOB_PREFERENCE_ACCESS_DENIED(9006, "Only candidates can use this feature"),

    // Recruiter request specific
    RECRUITER_REQUEST_NOT_FOUND(10001, "Recruiter request not found"),
    RECRUITER_REQUEST_PENDING_EXISTS(10002, "A pending recruiter request already exists"),
    RECRUITER_REQUEST_ALREADY_RECRUITER(10003, "User is already a recruiter"),
    RECRUITER_REQUEST_COMPANY_REQUIRED(10004, "Company ID is required for join company request"),
    RECRUITER_REQUEST_COMPANY_NOT_ALLOWED(10005, "Company ID is not allowed for independent recruiter request"),
    RECRUITER_REQUEST_ALREADY_REVIEWED(10006, "Recruiter request has already been reviewed"),
    COMPANY_NOT_APPROVED(10007, "Company is not approved, verified, and active"),
    COMPANY_OWNER_COMPANY_NOT_FOUND(10008, "Current recruiter does not own a company"),

    // Company ownership specific
    COMPANY_RECRUITER_ALREADY_IN_COMPANY(11001, "Recruiter already belongs to a company"),
    COMPANY_RECRUITER_ALREADY_OWNS_COMPANY(11002, "Recruiter already owns a company"),

    // Job recruiter company specific
    JOB_RECRUITER_REQUIRED(12001, "Only recruiters can create jobs"),
    JOB_RECRUITER_COMPANY_REQUIRED(12002, "Recruiter must belong to a company to create jobs"),
    JOB_COMPANY_NOT_APPROVED(12003, "Recruiter company must be approved, verified, and active to create jobs");

    public final int code;
    public final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
