package com.jobplatform.dao;

import com.jobplatform.model.Application;

import java.util.List;
import java.util.Optional;

public interface ApplicationDAO {
    Application save(Application application);
    Optional<Application> findById(Long id);
    List<Application> findAll();
    List<Application> findByJobId(Long jobId);
    List<Application> findByEmployeeId(Long employeeId);
    Optional<Application> findByJobIdAndEmployeeId(Long jobId, Long employeeId);
    void update(Application application);
    void delete(Long id);
}
