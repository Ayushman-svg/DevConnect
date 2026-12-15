package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponseDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectByID(Long projectId) {
        return toResponseDTO(getProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill).stream().map(this::toResponseDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream().map(this::toResponseDTO).toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        checkRequired(requestDTO.getTitle(), "Title");
        checkRequired(requestDTO.getDescription(), "Description");
        if (requestDTO.getStatus() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
        Project project = new Project();
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus());
        project.setOwner(getDeveloperOrThrow(requestDTO.getOwnerId()));
        return toResponseDTO(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, ReplaceProjectRequestDTO requestDTO) {
        Project project = getProjectOrThrow(projectId);
        checkRequired(requestDTO.getTitle(), "Title");
        checkRequired(requestDTO.getDescription(), "Description");
        if (requestDTO.getStatus() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
        project.setTitle(requestDTO.getTitle());
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus());
        project.setOwner(getDeveloperOrThrow(requestDTO.getOwnerId()));
        return toResponseDTO(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project project = getProjectOrThrow(projectId);
        if (requestDTO.getTitle() != null) checkRequired(requestDTO.getTitle(), "Title");
        if (requestDTO.getDescription() != null) checkRequired(requestDTO.getDescription(), "Description");
        if (requestDTO.getTitle() != null) project.setTitle(requestDTO.getTitle());
        if (requestDTO.getDescription() != null) project.setDescription(requestDTO.getDescription());
        if (requestDTO.getStatus() != null) project.setStatus(requestDTO.getStatus());
        if (requestDTO.getOwnerId() != null) project.setOwner(getDeveloperOrThrow(requestDTO.getOwnerId()));
        return toResponseDTO(projectRepository.save(project));
    }

    private Project getProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private Developer getDeveloperOrThrow(Long developerId) {
        if (developerId == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner ID is required");
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private void checkRequired(String value, String field) {
        if (value == null || value.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
    }

    private ProjectResponseDTO toResponseDTO(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setProjectId(project.getProjectId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setOwnerId(project.getOwner().getDeveloperId());
        response.setOwnerName(project.getOwner().getName());
        response.setMemberDeveloperIds(project.getMembers() == null ? List.of() : project.getMembers().stream()
                .map(member -> member.getDeveloper().getDeveloperId()).distinct().toList());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        return response;
    }
}
