package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponseDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return toResponseDTO(getDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill).stream().map(this::toResponseDTO).toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        checkRequired(requestDTO.getName(), "Name");
        checkRequired(requestDTO.getEmail(), "Email");
        checkRequired(requestDTO.getPhoneNumber(), "Phone number");
        checkRequired(requestDTO.getBio(), "Bio");
        checkDuplicate(requestDTO.getEmail(), requestDTO.getPhoneNumber(), null);

        Developer developer = new Developer();
        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience() == null ? null : requestDTO.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.setSkills(resolveSkills(requestDTO.getSkillIds()));

        return toResponseDTO(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO requestDTO) {
        Developer developer = getDeveloperOrThrow(developerId);
        checkRequired(requestDTO.getName(), "Name");
        checkRequired(requestDTO.getEmail(), "Email");
        checkRequired(requestDTO.getPhoneNumber(), "Phone number");
        checkRequired(requestDTO.getBio(), "Bio");
        checkDuplicate(requestDTO.getEmail(), requestDTO.getPhoneNumber(), developerId);

        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience() == null ? null : requestDTO.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.getSkills().clear();
        developer.getSkills().addAll(resolveSkills(requestDTO.getSkillIds()));

        return toResponseDTO(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer developer = getDeveloperOrThrow(developerId);
        if (requestDTO.getName() != null) checkRequired(requestDTO.getName(), "Name");
        if (requestDTO.getEmail() != null) checkRequired(requestDTO.getEmail(), "Email");
        if (requestDTO.getPhoneNumber() != null) checkRequired(requestDTO.getPhoneNumber(), "Phone number");
        if (requestDTO.getBio() != null) checkRequired(requestDTO.getBio(), "Bio");
        if (requestDTO.getEmail() != null || requestDTO.getPhoneNumber() != null) {
            checkDuplicate(
                    requestDTO.getEmail() == null ? developer.getEmail() : requestDTO.getEmail(),
                    requestDTO.getPhoneNumber() == null ? developer.getPhoneNumber() : requestDTO.getPhoneNumber(),
                    developerId);
        }
        if (requestDTO.getName() != null) developer.setName(requestDTO.getName());
        if (requestDTO.getEmail() != null) developer.setEmail(requestDTO.getEmail());
        if (requestDTO.getPhoneNumber() != null) developer.setPhoneNumber(requestDTO.getPhoneNumber());
        if (requestDTO.getBio() != null) developer.setBio(requestDTO.getBio());
        if (requestDTO.getCity() != null) developer.setCity(requestDTO.getCity());
        if (requestDTO.getYearsOfExperience() != null) developer.setYearsOfExperience(requestDTO.getYearsOfExperience().doubleValue());
        if (requestDTO.getGitHubUrl() != null) developer.setGithubInURL(requestDTO.getGitHubUrl());
        if (requestDTO.getLinkedInUrl() != null) developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        if (requestDTO.getSkillIds() != null) {
            developer.getSkills().clear();
            developer.getSkills().addAll(resolveSkills(requestDTO.getSkillIds()));
        }
        return toResponseDTO(developerRepository.save(developer));
    }

    private Developer getDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) return new ArrayList<>();
        List<Skill> skills = skillRepository.findAllById(skillIds);
        if (skills.size() != skillIds.stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more skill IDs do not exist");
        }
        return skills;
    }

    private void checkDuplicate(String email, String phoneNumber, Long currentId) {
        developerRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getDeveloperId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
            }
        });
        developerRepository.findByPhoneNumber(phoneNumber).ifPresent(existing -> {
            if (!existing.getDeveloperId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already registered");
            }
        });
    }

    private void checkRequired(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
    }

    private DeveloperResponseDTO toResponseDTO(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setDeveloperId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkillIds(developer.getSkills() == null ? List.of() : developer.getSkills().stream().map(Skill::getSkillId).toList());
        response.setSkills(developer.getSkills() == null ? List.of() : developer.getSkills().stream().map(Skill::getName).toList());
        response.setLinkedInURL(developer.getLinkedInURL());
        response.setGithubInURL(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }
}
