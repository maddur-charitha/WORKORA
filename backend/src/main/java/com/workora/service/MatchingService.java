package com.workora.service;

import com.workora.dto.MatchResponse;
import com.workora.model.Job;
import com.workora.model.WorkerProfile;
import com.workora.repository.JobRepository;
import com.workora.repository.WorkerProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class MatchingService {

    private final JobRepository jobRepository;

    private final WorkerProfileRepository profileRepository;

    private final WorkerProfileService profileService;

    public MatchingService(
            JobRepository jobRepository,
            WorkerProfileRepository profileRepository,
            WorkerProfileService profileService
    ) {
        this.jobRepository = jobRepository;
        this.profileRepository = profileRepository;
        this.profileService = profileService;
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> getRecommendedWorkers(
            Long jobId,
            Long employerId
    ) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found"
                        )
                );

        // Ensure the employer owns this job
        if (!job.getEmployer().getId().equals(employerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own this job"
            );
        }

        List<WorkerProfile> workers =
                profileRepository.findAll();

        List<MatchResponse> results = new ArrayList<>();

        for (WorkerProfile worker : workers) {

            // Exclude suspended accounts
            if (!"ACTIVE".equals(
                    worker.getUser().getStatus()
            )) {
                continue;
            }

            // Consider only worker accounts
            if (!"worker".equals(
                    worker.getUser().getRole()
            )) {
                continue;
            }

            // Exclude incomplete profiles
            if (worker.getSkills() == null ||
                    worker.getSkills().isBlank()) {
                continue;
            }

            MatchResponse match = calculateMatch(job, worker);

            results.add(match);
        }

        // Sort workers from highest to lowest score
        results.sort(
                Comparator.comparingInt(MatchResponse::score)
                        .reversed()
                        .thenComparing(
                            match -> match.worker().userId()
                        )
        );

        return results;
    }

    private MatchResponse calculateMatch(
            Job job,
            WorkerProfile worker
    ) {

        Set<String> requiredSkills =
                parseSkills(job.getRequiredSkills());

        Set<String> workerSkills =
                parseSkills(worker.getSkills());

        List<String> matchingSkills = new ArrayList<>();

        List<String> missingSkills = new ArrayList<>();

        // Compare required skills
        for (String skill : requiredSkills) {

            if (workerSkills.contains(skill)) {

                matchingSkills.add(skill);

            } else {

                missingSkills.add(skill);
            }
        }

        // Skills: maximum 65 points
        double skillScore = 0;

        if (!requiredSkills.isEmpty()) {

            skillScore =
                    ((double) matchingSkills.size()
                    / requiredSkills.size()) * 65;
        }

        // Location: maximum 20 points
        String jobLocation =
                normalize(job.getLocation());

        String workerLocation =
                normalize(worker.getLocation());

        double locationScore = 0;

        if (!workerLocation.isBlank() &&
                !jobLocation.isBlank() &&
                jobLocation.contains(workerLocation)) {

            locationScore = 20;
        }

        // Availability: maximum 15 points
        String jobShift =
                normalize(job.getShifts());

        String availability =
                normalize(worker.getAvailability());

        double availabilityScore = 0;

        if (!availability.isBlank() &&
                !jobShift.isBlank() &&
                (
                    availability.equals(jobShift) ||
                    availability.equals("flexible")
                )) {

            availabilityScore = 15;
        }

        int finalScore = (int) Math.round(
                skillScore
                + locationScore
                + availabilityScore
        );

        return new MatchResponse(
                profileService.toResponse(worker),
                finalScore,
                matchingSkills,
                missingSkills
        );
    }

    private Set<String> parseSkills(String skills) {

        Set<String> result = new LinkedHashSet<>();

        if (skills == null || skills.isBlank()) {

            return result;
        }

        String[] values = skills.split("[,;]+");

        for (String value : values) {

            String skill = normalize(value);

            if (!skill.isBlank()) {

                result.add(skill);
            }
        }

        return result;
    }

    private String normalize(String value) {

        return value == null
                ? ""
                : value.trim()
                    .toLowerCase(Locale.ROOT)
                    .replaceAll("\\s+", " ");
    }
}