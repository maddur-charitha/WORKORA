package com.workora.repository;

import com.workora.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByEmployer_Id(Long employerId);

    List<Job> findByStatus(String status);
}