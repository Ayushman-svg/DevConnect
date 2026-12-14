package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperByID(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    DeveloperResponseDTO replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO requestDTO);

    DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);
}
