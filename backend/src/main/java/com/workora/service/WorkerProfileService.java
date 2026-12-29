package com.workora.service;

import com.workora.dto.*;
import com.workora.model.*;
import com.workora.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WorkerProfileService {

    private final WorkerProfileRepository profileRepository;
    private final UserRepository userRepository;

    public WorkerProfileService(
            WorkerProfileRepository profileRepository,
            UserRepository userRepository
    ) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public WorkerProfileResponse getProfile(
            Long userId,
            Long currentUserId
    ) {

        if (!userId.equals(currentUserId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access this profile"
            );
        }

        WorkerProfile profile = profileRepository
                .findByUser_Id(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Worker profile not found"
                        )
                );

        return toResponse(profile);
    }

    @Transactional
    public WorkerProfileResponse saveProfile(
            Long userId,
            WorkerProfileRequest request
    ) {

        if (request.userId() != null &&
                !request.userId().equals(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot edit another user's profile"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        WorkerProfile profile = profileRepository
                .findByUser_Id(userId)
                .orElseGet(WorkerProfile::new);

        profile.setUser(user);

        profile.setTitle(request.title());
        profile.setLocation(request.location());
        profile.setSkills(request.skills());
        profile.setExperience(request.experience());
        profile.setAvailability(request.availability());
        profile.setHourlyRate(request.hourlyRate());
        profile.setBio(request.bio());

        return toResponse(
                profileRepository.save(profile)
        );
    }

    public WorkerProfileResponse toResponse(
            WorkerProfile profile
    ) {

        return new WorkerProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getFullName(),
                profile.getTitle(),
                profile.getSkills(),
                profile.getExperience(),
                profile.getAvailability(),
                profile.getLocation(),
                profile.getHourlyRate(),
                profile.getBio()
        );
    }
}