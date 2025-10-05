package com.jobplatform.dto;

import java.math.BigDecimal;

public class JobRequest {
    private String title;
    private String description;
    private BigDecimal pay;
    private String location;
    private String category;

    public JobRequest() {
    }

    public JobRequest(String title, String description, BigDecimal pay, String location, String category) {
        this.title = title;
        this.description = description;
        this.pay = pay;
        this.location = location;
        this.category = category;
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
}
