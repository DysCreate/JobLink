package com.jobplatform.dto;

public class AssignmentResponse {
    private Long jobId;
    private String jobTitle;

    private Long employerId;
    private String employerName;
    private String employerEmail;

    private Long employeeId;
    private String employeeName;
    private String employeeEmail;
    private String employeeJobTitle;
    private Integer employeeExperienceYears;
    private String employeeExperienceSummary;

    public AssignmentResponse() {}

    public AssignmentResponse(Long jobId, String jobTitle,
                              Long employerId, String employerName, String employerEmail,
                              Long employeeId, String employeeName, String employeeEmail,
                              String employeeJobTitle, Integer employeeExperienceYears, String employeeExperienceSummary) {
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.employerId = employerId;
        this.employerName = employerName;
        this.employerEmail = employerEmail;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.employeeEmail = employeeEmail;
        this.employeeJobTitle = employeeJobTitle;
        this.employeeExperienceYears = employeeExperienceYears;
        this.employeeExperienceSummary = employeeExperienceSummary;
    }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public Long getEmployerId() { return employerId; }
    public void setEmployerId(Long employerId) { this.employerId = employerId; }
    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }
    public String getEmployerEmail() { return employerEmail; }
    public void setEmployerEmail(String employerEmail) { this.employerEmail = employerEmail; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getEmployeeEmail() { return employeeEmail; }
    public void setEmployeeEmail(String employeeEmail) { this.employeeEmail = employeeEmail; }
    public String getEmployeeJobTitle() { return employeeJobTitle; }
    public void setEmployeeJobTitle(String employeeJobTitle) { this.employeeJobTitle = employeeJobTitle; }
    public Integer getEmployeeExperienceYears() { return employeeExperienceYears; }
    public void setEmployeeExperienceYears(Integer employeeExperienceYears) { this.employeeExperienceYears = employeeExperienceYears; }
    public String getEmployeeExperienceSummary() { return employeeExperienceSummary; }
    public void setEmployeeExperienceSummary(String employeeExperienceSummary) { this.employeeExperienceSummary = employeeExperienceSummary; }
}


