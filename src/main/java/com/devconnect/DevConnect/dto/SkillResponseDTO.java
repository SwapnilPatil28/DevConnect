package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.Skill;

public record SkillResponseDTO(Long id, String name, String category) {

    public static SkillResponseDTO from(Skill skill) {
        return new SkillResponseDTO(skill.getId(), skill.getName(), skill.getCategory());
    }
}
