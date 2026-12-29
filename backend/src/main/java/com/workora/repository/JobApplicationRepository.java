package com.workora.repository;

import com.workora.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByWorker_Id(Long workerId);

    List<JobApplication> findByJob_Id(Long jobId);

    List<JobApplication> findByJob_Employer_Id(Long employerId);

    boolean existsByWorker_IdAndJob_Id(
        Long workerId, Long jobId
    );
}