package com.jobplatform.dto;

public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String role; 
    private String jobTitle;
    private Integer experienceYears;
    private String experienceSummary;

    public RegisterRequest() {
    }

    public RegisterRequest(String name, String email, String password, String role, String jobTitle, Integer experienceYears, String experienceSummary) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.jobTitle = jobTitle;
        this.experienceYears = experienceYears;
        this.experienceSummary = experienceSummary;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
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
}
