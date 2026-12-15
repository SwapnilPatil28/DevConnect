package com.devconnect.DevConnect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DeveloperProjectApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void developerAndProjectEndpointsUseDtosAndPersistUpdates() throws Exception {
        jdbcTemplate.update("INSERT INTO skills (name, category) VALUES (?, ?)", "Java", "Backend");
        Long javaSkillId = jdbcTemplate.queryForObject(
                "SELECT skill_id FROM skills WHERE name = ?", Long.class, "Java");

        MvcResult developerResult = mockMvc.perform(post("/api/v1/developers")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"API Developer","email":"api-dev@example.com",
                                 "phoneNumber":"+12345678901","bio":"Backend developer",
                                 "yearsOfExperience":4.0,"skillIds":[%d]}
                                """.formatted(javaSkillId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.skills[0].name").value("Java"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn();
        long developerId = readId(developerResult, "id");

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("api-dev@example.com"));
        mockMvc.perform(get("/api/v1/developers/{id}", developerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phoneNumber").value("+12345678901"))
                .andExpect(jsonPath("$.projectsOwned").doesNotExist());
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "missing"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        mockMvc.perform(put("/api/v1/developers/{id}", developerId)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Updated Developer","email":"api-dev@example.com",
                                 "phoneNumber":"+12345678901","bio":"Updated bio",
                                 "yearsOfExperience":5.0,"skillIds":[%d]}
                                """.formatted(javaSkillId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Developer"));
        mockMvc.perform(patch("/api/v1/developers/{id}", developerId)
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\"Patched Developer\",\"bio\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Patched Developer"))
                .andExpect(jsonPath("$.bio").value("Updated bio"))
                .andExpect(jsonPath("$.phoneNumber").value("+12345678901"));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Duplicate","email":"api-dev@example.com",
                                 "phoneNumber":"+12345678902","bio":"Duplicate",
                                 "yearsOfExperience":1.0}
                                """))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/v1/developers/999999"))
                .andExpect(status().isNotFound());

        MvcResult secondDeveloperResult = mockMvc.perform(post("/api/v1/developers")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Project Owner","email":"project-owner@example.com",
                                 "phoneNumber":"+12345678903","bio":"Owner",
                                 "yearsOfExperience":2.0}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long secondDeveloperId = readId(secondDeveloperResult, "id");

        MvcResult projectResult = mockMvc.perform(post("/api/v1/projects")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"projectTitle":"API Project","description":"Project description",
                                 "ownerId":%d,"techStackSkillIds":[%d],"githubUrl":"https://github.com/example/api"}
                                """.formatted(secondDeveloperId, javaSkillId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.techStack[0].name").value("Java"))
                .andReturn();
        long projectId = readId(projectResult, "projectId");

        jdbcTemplate.update(
                "INSERT INTO project_members (developer_id, project_id, role, joined_at) VALUES (?, ?, ?, CURRENT_TIMESTAMP)",
                developerId, projectId, "CONTRIBUTOR");

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectTitle").value("API Project"));
        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(secondDeveloperId));
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "JAVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "missing"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
        mockMvc.perform(get("/api/v1/projects/developers/{id}", developerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(projectId));
        mockMvc.perform(get("/api/v1/projects/developers/999999"))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/v1/developers/{id}", developerId)
                        .contentType(APPLICATION_JSON)
                        .content("{\"email\":\"project-owner@example.com\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/v1/developers/{id}", developerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("api-dev@example.com"));

        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"projectTitle":"Updated Project","description":"Updated description",
                                 "ownerId":%d,"techStackSkillIds":[%d],"githubUrl":"https://github.com/example/updated"}
                                """.formatted(secondDeveloperId, javaSkillId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Updated Project"));
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(APPLICATION_JSON)
                        .content("{\"projectTitle\":\"Patched Project\",\"description\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Patched Project"))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.githubUrl").value("https://github.com/example/updated"));
        mockMvc.perform(get("/api/v1/projects/999999"))
                .andExpect(status().isNotFound());
    }

    private long readId(MvcResult result, String property) throws Exception {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(property) + "\"\\s*:\\s*(\\d+)")
                .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("Response did not contain numeric field " + property);
        }
        return Long.parseLong(matcher.group(1));
    }
}
