package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = getDeveloperOrThrow(developerId);
        return toResponseDTO(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {

        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill is required");
        }

        return developerRepository.findDevelopersBySkill(skill.trim())
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {

        if (developerRepository.findByEmailIgnoreCase(requestDTO.getEmail().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        if (developerRepository.findByPhoneNumber(requestDTO.getPhoneNumber().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
        }

        Developer developer = new Developer();

        developer.setName(requestDTO.getName().trim());
        developer.setEmail(requestDTO.getEmail().trim());
        developer.setPhoneNumber(requestDTO.getPhoneNumber().trim());
        developer.setBio(requestDTO.getBio().trim());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.setCity(requestDTO.getCity());

        Developer savedDeveloper = developerRepository.save(developer);

        return toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId,
                                                 UpdateDeveloperRequestDTO requestDTO) {

        Developer developer = getDeveloperOrThrow(developerId);

        requireNotBlank(requestDTO.getName(), "Name is required");
        requireNotBlank(requestDTO.getEmail(), "Email is required");
        requireNotBlank(requestDTO.getPhoneNumber(), "Phone number is required");
        requireNotBlank(requestDTO.getBio(), "Bio is required");

        if (requestDTO.getYearsOfExperience() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Years of experience is required");
        }

        checkEmailAvailable(requestDTO.getEmail(), developerId);
        checkPhoneAvailable(requestDTO.getPhoneNumber(), developerId);

        developer.setName(requestDTO.getName().trim());
        developer.setEmail(requestDTO.getEmail().trim());
        developer.setPhoneNumber(requestDTO.getPhoneNumber().trim());
        developer.setBio(requestDTO.getBio().trim());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.setCity(requestDTO.getCity());

        return toResponseDTO(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId,
                                                UpdateDeveloperRequestDTO updatedValues) {

        Developer developer = getDeveloperOrThrow(developerId);

        if (updatedValues.getName() != null) {
            requireNotBlank(updatedValues.getName(), "Name cannot be blank");
            developer.setName(updatedValues.getName().trim());
        }

        if (updatedValues.getEmail() != null) {
            requireNotBlank(updatedValues.getEmail(), "Email cannot be blank");
            checkEmailAvailable(updatedValues.getEmail(), developerId);
            developer.setEmail(updatedValues.getEmail().trim());
        }

        if (updatedValues.getPhoneNumber() != null) {
            requireNotBlank(updatedValues.getPhoneNumber(), "Phone number cannot be blank");
            checkPhoneAvailable(updatedValues.getPhoneNumber(), developerId);
            developer.setPhoneNumber(updatedValues.getPhoneNumber().trim());
        }

        if (updatedValues.getBio() != null) {
            requireNotBlank(updatedValues.getBio(), "Bio cannot be blank");
            developer.setBio(updatedValues.getBio().trim());
        }

        if (updatedValues.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(
                    updatedValues.getYearsOfExperience().doubleValue());
        }

        if (updatedValues.getGitHubUrl() != null) {
            developer.setGithubInURL(updatedValues.getGitHubUrl());
        }

        if (updatedValues.getLinkedInUrl() != null) {
            developer.setLinkedInURL(updatedValues.getLinkedInUrl());
        }

        if (updatedValues.getCity() != null) {
            developer.setCity(updatedValues.getCity());
        }

        return toResponseDTO(developerRepository.save(developer));
    }

    private Developer getDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private void checkEmailAvailable(String email, Long currentDeveloperId) {
        developerRepository.findByEmailIgnoreCase(email.trim())
                .filter(existing -> !existing.getDeveloperId().equals(currentDeveloperId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Email already exists");
                });
    }

    private void checkPhoneAvailable(String phoneNumber, Long currentDeveloperId) {
        developerRepository.findByPhoneNumber(phoneNumber.trim())
                .filter(existing -> !existing.getDeveloperId().equals(currentDeveloperId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Phone number already exists");
                });
    }

    private void requireNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private DeveloperResponseDTO toResponseDTO(Developer developer) {

        List<String> skillNames = developer.getSkills() == null
                ? List.of()
                : developer.getSkills()
                .stream()
                .map(Skill::getName)
                .toList();

        return new DeveloperResponseDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                skillNames,
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                developer.getYearsOfExperience(),
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }
}