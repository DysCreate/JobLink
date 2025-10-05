package com.jobplatform.dao;

import com.jobplatform.model.Job;

import java.util.List;
import java.util.Optional;

public interface JobDAO {
    Job save(Job job);
    Optional<Job> findById(Long id);
    List<Job> findAll();
    List<Job> findByEmployerId(Long employerId);
    List<Job> findByStatus(Job.Status status);
    void update(Job job);
    void delete(Long id);
}
