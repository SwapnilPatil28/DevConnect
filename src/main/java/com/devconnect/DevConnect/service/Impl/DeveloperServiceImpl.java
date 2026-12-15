package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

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
        return developerRepository.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).map(DeveloperResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        ensureUniqueContact(request.getEmail(), request.getPhoneNumber(), null);

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponseDTO> replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Optional<Developer> foundDeveloper = developerRepository.findById(developerId);
        if (foundDeveloper.isEmpty()) {
            return Optional.empty();
        }

        requireFullUpdateFields(request);
        ensureUniqueContact(request.getEmail(), request.getPhoneNumber(), developerId);
        Developer developer = foundDeveloper.get();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds()));

        return Optional.of(DeveloperResponseDTO.from(developerRepository.save(developer)));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponseDTO> updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Optional<Developer> foundDeveloper = developerRepository.findById(developerId);
        if (foundDeveloper.isEmpty()) {
            return Optional.empty();
        }

        Developer developer = foundDeveloper.get();
        String email = request.getEmail() == null ? developer.getEmail() : request.getEmail();
        String phoneNumber = request.getPhoneNumber() == null
                ? developer.getPhoneNumber()
                : request.getPhoneNumber();
        ensureUniqueContact(email, phoneNumber, developerId);

        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getSkillIds() != null) developer.setSkills(resolveSkills(request.getSkillIds()));

        return Optional.of(DeveloperResponseDTO.from(developerRepository.save(developer)));
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        if (skillIds.stream().anyMatch(id -> id == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill IDs cannot contain null");
        }

        List<Long> distinctIds = new ArrayList<>(new LinkedHashSet<>(skillIds));
        List<Skill> skills = skillRepository.findAllById(distinctIds);
        if (skills.size() != distinctIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more skills were not found");
        }
        return skills;
    }

    private void ensureUniqueContact(String email, String phoneNumber, Long currentDeveloperId) {
        boolean duplicate;
        if (currentDeveloperId == null) {
            duplicate = developerRepository.existsByEmailOrPhoneNumber(email, phoneNumber);
        } else {
            duplicate = developerRepository.existsByEmailAndDeveloperIdNot(email, currentDeveloperId)
                    || developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, currentDeveloperId);
        }
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number is already in use");
        }
    }

    private void requireFullUpdateFields(UpdateDeveloperRequestDTO request) {
        if (request.getName() == null || request.getEmail() == null || request.getPhoneNumber() == null
                || request.getBio() == null || request.getYearsOfExperience() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "PUT requires name, email, phoneNumber, bio, and yearsOfExperience");
        }
    }
}
