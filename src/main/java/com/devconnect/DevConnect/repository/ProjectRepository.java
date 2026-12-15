package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findDistinctByTechStackSkillName(@Param("skillName") String skillName);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members pm " +
            "WHERE p.owner.developerId = :developerId OR pm.developer.developerId = :developerId")
    List<Project> findDistinctByDeveloperId(@Param("developerId") Long developerId);
}
