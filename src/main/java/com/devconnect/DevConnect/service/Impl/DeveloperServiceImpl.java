package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    // In Memory Storage
    // ConcurrentHashMap - Thread safe hashmap - safe for concurrent requests.
    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);


    @Override
    public List<Developer> getAllDevelopers() {

        return new ArrayList<>(developerStore.values());

    }

    @Override
    public Developer getDeveloperByID(Long developerId) {
        if(!developerStore.containsKey(developerId)) {
            return null;
        }

        return developerStore.get(developerId);

    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        List<Developer> developersWithSkill = new ArrayList<>();

        for(Developer developer : developerStore.values()) {
            if (developer.getSkills().contains(skill)) {
                developersWithSkill.add(developer);
            }
        }

        return developersWithSkill;
    }

    @Override
    public Developer addDeveloper(Developer newDeveloper) {
        //Duplicate Check
        for(Developer existingDeveloper : developerStore.values()) {
            if (existingDeveloper.getEmail().equals(newDeveloper.getEmail()) ||
                    existingDeveloper.getPhoneNumber().equals(newDeveloper.getPhoneNumber())) {
                return null;
            }
        }

        newDeveloper.setId(idCounter.getAndIncrement());
        if(newDeveloper.getId() > 3) {
            newDeveloper.addSkill("React");
            newDeveloper.addSkill("Java");
        }
        newDeveloper.addSkill("JavaScript");
        newDeveloper.addSkill("Python");
        newDeveloper.addSkill("Numpy");

        developerStore.put(newDeveloper.getId(), newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {

        if(!developerStore.containsKey(developerId)) {
            return null;
        }

        developerStore.remove(developerId);
        newDeveloper.setId(developerId);
        developerStore.put(developerId, newDeveloper);

        return newDeveloper;

    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        Developer developer = developerStore.get(developerId);

        if (developer == null) {
            return null;
        }

        if (updatedValues.containsKey("name")) {
            developer.setName((String) updatedValues.get("name"));
        }
        if (updatedValues.containsKey("email")) {
            developer.setEmail((String) updatedValues.get("email"));
        }
        if (updatedValues.containsKey("phoneNumber")) {
            developer.setPhoneNumber((String) updatedValues.get("phoneNumber"));
        }
        if (updatedValues.containsKey("bio")) {
            developer.setBio((String) updatedValues.get("bio"));
        }
        if (updatedValues.containsKey("city")) {
            developer.setCity((String) updatedValues.get("city"));
        }
        if (updatedValues.containsKey("linkedInURL")) {
            developer.setLinkedInURL((String) updatedValues.get("linkedInURL"));
        }
        if (updatedValues.containsKey("githubInURL")) {
            developer.setGithubInURL((String) updatedValues.get("githubInURL"));
        }
        if (updatedValues.containsKey("yearsOfExperience")) {
            Object value = updatedValues.get("yearsOfExperience");
            developer.setYearsOfExperience(value instanceof Number
                    ? ((Number) value).doubleValue()
                    : null);
        }
        if (updatedValues.containsKey("skills")) {
            Object value = updatedValues.get("skills");
            if (value instanceof List<?> skills) {
                developer.setSkills(skills.stream()
                        .filter(skill -> skill instanceof String)
                        .map(skill -> (String) skill)
                        .toList());
            }
        }

        return developer;
    }
}
