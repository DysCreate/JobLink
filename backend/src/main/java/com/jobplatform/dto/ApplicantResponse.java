package com.jobplatform.dto;

import com.jobplatform.model.Application;
import com.jobplatform.model.User;

import java.time.LocalDateTime;

public class ApplicantResponse {
    private Long applicationId;
    private Long employeeId;
    private String employeeName;
    private String employeeEmail;
    private String jobTitle;
    private Integer experienceYears;
    private String experienceSummary;
    private String applicationStatus;
    private LocalDateTime appliedAt;

    public ApplicantResponse() {}

    public ApplicantResponse(Long applicationId, Long employeeId, String employeeName, 
                           String employeeEmail, String jobTitle, Integer experienceYears, 
                           String experienceSummary, String applicationStatus, LocalDateTime appliedAt) {
        this.applicationId = applicationId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.employeeEmail = employeeEmail;
        this.jobTitle = jobTitle;
        this.experienceYears = experienceYears;
        this.experienceSummary = experienceSummary;
        this.applicationStatus = applicationStatus;
        this.appliedAt = appliedAt;
    }

    public static ApplicantResponse fromApplication(Application application) {
        User employee = application.getEmployee();
        return new ApplicantResponse(
            application.getId(),
            employee.getId(),
            employee.getName(),
            employee.getEmail(),
            employee.getJobTitle(),
            employee.getExperienceYears(),
            employee.getExperienceSummary(),
            application.getStatus().toString(),
            application.getAppliedAt()
        );
    }

    // Getters and Setters
    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public void setEmployeeEmail(String employeeEmail) {
        this.employeeEmail = employeeEmail;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getExperienceSummary() {
        return experienceSummary;
    }

    public void setExperienceSummary(String experienceSummary) {
        this.experienceSummary = experienceSummary;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }
}
