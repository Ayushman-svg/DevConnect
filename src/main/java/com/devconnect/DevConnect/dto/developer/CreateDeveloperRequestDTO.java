package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

public class CreateDeveloperRequestDTO {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{7,14}$")
    private String phoneNumber;

    @NotBlank(message = "Bio is required")
    @Size(max = 2000)
    private String bio;

    @NotNull(message = "Experience is required")
    @Min(0)
    @Max(60)
    private Integer yearsOfExperience;

    @Pattern(regexp = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$")
    private String gitHubUrl;

    @Size(max = 255)
    private String linkedInUrl;

    @Size(max = 100)
    private String city;

    public CreateDeveloperRequestDTO() {
    }

    public CreateDeveloperRequestDTO(String name, String email, String phoneNumber,
                                     String bio, Integer yearsOfExperience,
                                     String gitHubUrl, String linkedInUrl) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.yearsOfExperience = yearsOfExperience;
        this.gitHubUrl = gitHubUrl;
        this.linkedInUrl = linkedInUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}