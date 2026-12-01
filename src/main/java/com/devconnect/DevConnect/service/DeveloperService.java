package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Developer;

import java.util.List;

public interface DeveloperService {

    /*

     */
    public List<Developer> getAllDevelopers();


    public Developer getDeveloperById(Long developerId);

    public List<Developer> getDevelopersBySkill(String skill);

    public Developer createDeveloper(Developer newDeveloper);

    public Developer updateDeveloper(Long developerId, Developer developer);

    public boolean deleteDeveloper(Long developerId);

    public Developer getDeveloperByEmail(String email);

    public Developer getDeveloperByPhone(String phoneNo);

}
