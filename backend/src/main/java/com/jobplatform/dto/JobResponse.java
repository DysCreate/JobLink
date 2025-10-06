package com.jobplatform.dto;

import com.jobplatform.model.Job;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private BigDecimal pay;
    private String location;
    private String category;
    private String status;
    private Long employerId;
    private String employerName;
    private String employerEmail;
    private LocalDateTime createdAt;

    public JobResponse() {
    }

    public JobResponse(Long id, String title, String description, BigDecimal pay, String location, 
                       String category, String status, Long employerId, String employerName, 
                       String employerEmail, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.pay = pay;
        this.location = location;
        this.category = category;
        this.status = status;
        this.employerId = employerId;
        this.employerName = employerName;
        this.employerEmail = employerEmail;
        this.createdAt = createdAt;
    }

    public static JobResponse fromJob(Job job) {
        // Safely handle null employer
        Long employerId = null;
        String employerName = null;
        String employerEmail = null;
        
        if (job.getEmployer() != null) {
            employerId = job.getEmployer().getId();
            employerName = job.getEmployer().getName();
            employerEmail = job.getEmployer().getEmail();
        }
        
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getPay(),
                job.getLocation(),
                job.getCategory(),
                job.getStatus() != null ? job.getStatus().name() : "OPEN",
                employerId,
                employerName,
                employerEmail,
                job.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPay() {
        return pay;
    }

    public void setPay(BigDecimal pay) {
        this.pay = pay;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getEmployerId() {
        return employerId;
    }

    public void setEmployerId(Long employerId) {
        this.employerId = employerId;
    }

    public String getEmployerName() {
        return employerName;
    }

    public void setEmployerName(String employerName) {
        this.employerName = employerName;
    }

    public String getEmployerEmail() {
        return employerEmail;
    }

    public void setEmployerEmail(String employerEmail) {
        this.employerEmail = employerEmail;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
