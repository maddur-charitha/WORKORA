package com.workora.repository;

import com.workora.model.WorkerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WorkerProfileRepository
        extends JpaRepository<WorkerProfile, Long> {

    Optional<WorkerProfile> findByUser_Id(Long userId);
}