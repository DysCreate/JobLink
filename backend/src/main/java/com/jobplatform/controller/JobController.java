package com.jobplatform.controller;

import com.jobplatform.dao.*;
import com.jobplatform.dto.ErrorResponse;
import com.jobplatform.dto.JobRequest;
import com.jobplatform.dto.JobResponse;
import com.jobplatform.dto.ApplicantResponse;
import com.jobplatform.model.Application;
import com.jobplatform.model.Job;
import com.jobplatform.model.User;
import com.jobplatform.util.JWTUtil;
import io.javalin.http.Context;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class JobController {
    private final JobDAO jobDAO = new JobDAOImpl();
    private final UserDAO userDAO = new UserDAOImpl();
    private final ApplicationDAO applicationDAO = new ApplicationDAOImpl();

    public void createJob(Context ctx) {
        try {
            System.out.println("DEBUG: createJob() called");
            // Get user ID from JWT token
            Long userId = (Long) ctx.attribute("userId");
            String userRole = (String) ctx.attribute("role");
            System.out.println("DEBUG: User ID: " + userId + ", Role: " + userRole);

            // Only employers can create jobs
            if (!"EMPLOYER".equals(userRole)) {
                ctx.status(403).json(new ErrorResponse("FORBIDDEN", "Only employers can create jobs"));
                return;
            }

            JobRequest request = ctx.bodyAsClass(JobRequest.class);
            System.out.println("DEBUG: Job request - Title: " + request.getTitle() + ", Pay: " + request.getPay());

            // Validate input
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Title is required"));
                return;
            }
            if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Description is required"));
                return;
            }
            if (request.getPay() == null || request.getPay().doubleValue() <= 0) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Pay must be greater than 0"));
                return;
            }
            if (request.getLocation() == null || request.getLocation().trim().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Location is required"));
                return;
            }

            System.out.println("DEBUG: Fetching employer with ID: " + userId);
            // Get employer
            Optional<User> employerOptional = userDAO.findById(userId);
            if (employerOptional.isEmpty()) {
                System.err.println("ERROR: Employer not found with ID: " + userId);
                ctx.status(404).json(new ErrorResponse("USER_NOT_FOUND", "Employer not found"));
                return;
            }

            System.out.println("DEBUG: Creating job object");
            // Create job
            Job job = new Job();
            job.setTitle(request.getTitle());
            job.setDescription(request.getDescription());
            job.setPay(request.getPay());
            job.setLocation(request.getLocation());
            job.setCategory(request.getCategory());
            job.setStatus(Job.Status.OPEN);
            job.setEmployer(employerOptional.get());

            System.out.println("DEBUG: Saving job to database");
            job = jobDAO.save(job);
            System.out.println("DEBUG: Job saved with ID: " + job.getId());

            System.out.println("DEBUG: Converting job to response");
            JobResponse response = JobResponse.fromJob(job);
            System.out.println("DEBUG: Job successfully created and converted to response");
            
            ctx.status(201).json(response);
        } catch (Exception e) {
            System.err.println("ERROR in createJob: " + e.getClass().getName());
            System.err.println("ERROR message: " + e.getMessage());
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred while creating the job"));
        }
    }

    public void getAllJobs(Context ctx) {
        try {
            System.out.println("DEBUG: getAllJobs() called");
            List<Job> jobs = jobDAO.findAll();
            System.out.println("DEBUG: Found " + jobs.size() + " jobs");
            
            List<JobResponse> response = jobs.stream()
                    .map(job -> {
                        System.out.println("DEBUG: Converting job " + job.getId() + " to response");
                        return JobResponse.fromJob(job);
                    })
                    .collect(Collectors.toList());
            
            System.out.println("DEBUG: Successfully converted all jobs to response");
            ctx.status(200).json(response);
        } catch (Exception e) {
            System.err.println("ERROR in getAllJobs: " + e.getClass().getName());
            System.err.println("ERROR message: " + e.getMessage());
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred while fetching jobs"));
        }
    }

    public void getJobById(Context ctx) {
        try {
            Long jobId = Long.parseLong(ctx.pathParam("id"));
            Optional<Job> jobOptional = jobDAO.findById(jobId);

            if (jobOptional.isEmpty()) {
                ctx.status(404).json(new ErrorResponse("JOB_NOT_FOUND", "Job not found"));
                return;
            }

            ctx.status(200).json(JobResponse.fromJob(jobOptional.get()));
        } catch (NumberFormatException e) {
            ctx.status(400).json(new ErrorResponse("INVALID_ID", "Invalid job ID"));
        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred while fetching the job"));
        }
    }

    public void assignJob(Context ctx) {
        try {
            Long jobId = Long.parseLong(ctx.pathParam("id"));
            Long userId = (Long) ctx.attribute("userId");
            String userRole = (String) ctx.attribute("role");

            // Only employees can take jobs
            if (!"EMPLOYEE".equals(userRole)) {
                ctx.status(403).json(new ErrorResponse("FORBIDDEN", "Only employees can take jobs"));
                return;
            }

            // Get job
            Optional<Job> jobOptional = jobDAO.findById(jobId);
            if (jobOptional.isEmpty()) {
                ctx.status(404).json(new ErrorResponse("JOB_NOT_FOUND", "Job not found"));
                return;
            }

            Job job = jobOptional.get();

            // Check if job is already assigned
            if (job.getStatus() != Job.Status.OPEN) {
                ctx.status(400).json(new ErrorResponse("JOB_NOT_AVAILABLE", "Job is not available"));
                return;
            }

            // Get employee
            Optional<User> employeeOptional = userDAO.findById(userId);
            if (employeeOptional.isEmpty()) {
                ctx.status(404).json(new ErrorResponse("USER_NOT_FOUND", "Employee not found"));
                return;
            }

            // Check if employee has already applied
            Optional<Application> existingApplication = applicationDAO.findByJobIdAndEmployeeId(jobId, userId);
            if (existingApplication.isPresent()) {
                ctx.status(400).json(new ErrorResponse("ALREADY_APPLIED", "You have already applied to this job"));
                return;
            }

            // Create application and update job status
            Application application = new Application();
            application.setJob(job);
            application.setEmployee(employeeOptional.get());
            application.setStatus(Application.Status.ACCEPTED);

            applicationDAO.save(application);

            // Update job status to ASSIGNED
            job.setStatus(Job.Status.ASSIGNED);
            jobDAO.update(job);

            // Return job details along with contact info if assigned
            JobResponse base = JobResponse.fromJob(job);
            ctx.status(200).json(base);
            // Return assignment details including both parties' contact info
            ctx.status(200).json(new com.jobplatform.dto.AssignmentResponse(
                    job.getId(),
                    job.getTitle(),
                    job.getEmployer().getId(),
                    job.getEmployer().getName(),
                    job.getEmployer().getEmail(),
                    employeeOptional.get().getId(),
                    employeeOptional.get().getName(),
                    employeeOptional.get().getEmail(),
                    employeeOptional.get().getJobTitle(),
                    employeeOptional.get().getExperienceYears(),
                    employeeOptional.get().getExperienceSummary()
            ));
        } catch (NumberFormatException e) {
            ctx.status(400).json(new ErrorResponse("INVALID_ID", "Invalid job ID"));
        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred while assigning the job"));
        }
    }

    public void getUserJobs(Context ctx) {
        try {
            Long userId = Long.parseLong(ctx.pathParam("id"));
            Long requestUserId = (Long) ctx.attribute("userId");

            // Users can only view their own jobs
            if (!userId.equals(requestUserId)) {
                ctx.status(403).json(new ErrorResponse("FORBIDDEN", "You can only view your own jobs"));
                return;
            }

            // Get user
            Optional<User> userOptional = userDAO.findById(userId);
            if (userOptional.isEmpty()) {
                ctx.status(404).json(new ErrorResponse("USER_NOT_FOUND", "User not found"));
                return;
            }

            User user = userOptional.get();

            if (user.getRole() == User.Role.EMPLOYER) {
                // Get jobs posted by employer
                List<Job> jobs = jobDAO.findByEmployerId(userId);
                List<JobResponse> response = jobs.stream()
                        .map(JobResponse::fromJob)
                        .collect(Collectors.toList());
                ctx.status(200).json(response);
            } else {
                // Get jobs taken by employee
                List<Application> applications = applicationDAO.findByEmployeeId(userId);
                List<JobResponse> response = applications.stream()
                        .map(app -> JobResponse.fromJob(app.getJob()))
                        .collect(Collectors.toList());
                ctx.status(200).json(response);
            }
        } catch (NumberFormatException e) {
            ctx.status(400).json(new ErrorResponse("INVALID_ID", "Invalid user ID"));
        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred while fetching user jobs"));
        }
    }

    public void deleteJob(Context ctx) {
        try {
            Long jobId = Long.parseLong(ctx.pathParam("id"));
            Long userId = (Long) ctx.attribute("userId");
            String userRole = (String) ctx.attribute("role");

            if (!"EMPLOYER".equals(userRole)) {
                ctx.status(403).json(new ErrorResponse("FORBIDDEN", "Only employers can delete jobs"));
                return;
            }

            Optional<Job> jobOptional = jobDAO.findById(jobId);
            if (jobOptional.isEmpty()) {
                ctx.status(404).json(new ErrorResponse("JOB_NOT_FOUND", "Job not found"));
                return;
            }

            Job job = jobOptional.get();
            if (job.getEmployer() == null || !job.getEmployer().getId().equals(userId)) {
                ctx.status(403).json(new ErrorResponse("FORBIDDEN", "You can only delete your own job posts"));
                return;
            }

            jobDAO.delete(jobId);
            ctx.status(204);
        } catch (NumberFormatException e) {
            ctx.status(400).json(new ErrorResponse("INVALID_ID", "Invalid job ID"));
        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred while deleting the job"));
        }
    }

    public void getJobApplicants(Context ctx) {
        try {
            Long jobId = Long.parseLong(ctx.pathParam("id"));
            Long userId = (Long) ctx.attribute("userId");
            String userRole = (String) ctx.attribute("role");

            // Only employers can view applicants
            if (!"EMPLOYER".equals(userRole)) {
                ctx.status(403).json(new ErrorResponse("FORBIDDEN", "Only employers can view job applicants"));
                return;
            }

            // Verify the job exists and belongs to the requesting employer
            Optional<Job> jobOptional = jobDAO.findById(jobId);
            if (jobOptional.isEmpty()) {
                ctx.status(404).json(new ErrorResponse("JOB_NOT_FOUND", "Job not found"));
                return;
            }

            Job job = jobOptional.get();
            if (job.getEmployer() == null || !job.getEmployer().getId().equals(userId)) {
                ctx.status(403).json(new ErrorResponse("FORBIDDEN", "You can only view applicants for your own jobs"));
                return;
            }

            // Get all applications for this job
            List<Application> applications = applicationDAO.findByJobId(jobId);
            List<ApplicantResponse> applicants = applications.stream()
                    .map(ApplicantResponse::fromApplication)
                    .collect(Collectors.toList());

            ctx.status(200).json(applicants);
        } catch (NumberFormatException e) {
            ctx.status(400).json(new ErrorResponse("INVALID_ID", "Invalid job ID"));
        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred while fetching job applicants"));
        }
    }
}
