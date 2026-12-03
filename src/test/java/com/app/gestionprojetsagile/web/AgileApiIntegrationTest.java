package com.app.gestionprojetsagile.web;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end scenario through the REST API, with JWT and an in-memory H2 database.
 */
@SpringBootTest
class AgileApiIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/backlogs")).andExpect(status().isUnauthorized());
    }

    @Test
    void developerCannotCreateAProductBacklog() throws Exception {
        String devToken = register("DEVELOPER", "java");

        mvc.perform(post("/api/backlogs").header("Authorization", bearer(devToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Projet\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidPayloadReturns400() throws Exception {
        String poToken = register("PRODUCT_OWNER");

        mvc.perform(post("/api/backlogs").header("Authorization", bearer(poToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void fullAgileScenario() throws Exception {
        String po = register("PRODUCT_OWNER");
        String sm = register("SCRUM_MASTER");
        String skill = "java-" + UUID.randomUUID().toString().substring(0, 6); // unique: deterministic auto-assign
        String dev = register("DEVELOPER", skill);

        // Product Owner: backlog, epic, stories, prioritisation
        long backlogId = id(postJson(po, "/api/backlogs", "{\"name\":\"E-commerce\"}", 201));
        long epicId = id(postJson(po, "/api/backlogs/" + backlogId + "/epics", "{\"title\":\"Paiement\"}", 201));
        long payId = id(postJson(po, "/api/backlogs/" + backlogId + "/user-stories", """
                {"title":"Payer par carte","epicId":%d,"moscow":"MUST_HAVE",
                 "businessValue":9,"urgency":8,"riskReduction":5,"storyPoints":3}
                """.formatted(epicId), 201));
        postJson(po, "/api/backlogs/" + backlogId + "/user-stories", """
                {"title":"Thème sombre","moscow":"COULD_HAVE","businessValue":2,"storyPoints":5}
                """, 201);

        mvc.perform(post("/api/backlogs/" + backlogId + "/prioritize").param("technique", "WSJF")
                        .header("Authorization", bearer(po)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderedUserStories[0].title").value("Payer par carte"));

        // Scrum Master: sprint planning
        LocalDate today = LocalDate.now();
        long sprintId = id(postJson(sm, "/api/backlogs/" + backlogId + "/sprints", """
                {"name":"Sprint 1","startDate":"%s","endDate":"%s"}
                """.formatted(today, today.plusDays(14)), 201));
        postJson(sm, "/api/sprints/" + sprintId + "/user-stories", "{\"userStoryIds\":[" + payId + "]}", 200);
        postJson(sm, "/api/sprints/" + sprintId + "/start", "", 200);

        // Developer: task life cycle -> story completed automatically (Observer)
        long taskId = id(postJson(dev, "/api/user-stories/" + payId + "/tasks",
                "{\"title\":\"API paiement\",\"requiredSkill\":\"" + skill + "\"}", 201));
        postJson(sm, "/api/tasks/" + taskId + "/auto-assign", "", 200);
        patchJson(dev, "/api/tasks/" + taskId + "/status", "{\"status\":\"IN_PROGRESS\"}");
        patchJson(dev, "/api/tasks/" + taskId + "/status", "{\"status\":\"DONE\"}");

        mvc.perform(get("/api/user-stories/" + payId).header("Authorization", bearer(dev)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        // Reporting
        mvc.perform(get("/api/sprints/" + sprintId + "/progress").header("Authorization", bearer(sm)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedPoints").value(3))
                .andExpect(jsonPath("$.completionPercent").value(100.0));
        mvc.perform(get("/api/sprints/" + sprintId + "/burndown").header("Authorization", bearer(sm)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPoints").value(3));
        mvc.perform(get("/api/dashboard/me").header("Authorization", bearer(po)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.myBacklogs[0].doneStories").value(1));
    }

    // ------------------------------------------------------------------ helpers

    private String register(String role, String... skills) throws Exception {
        String username = role.toLowerCase() + "_" + UUID.randomUUID().toString().substring(0, 8);
        String skillsJson = skills.length == 0 ? "[]" : "[\"" + String.join("\",\"", skills) + "\"]";
        String body = """
                {"username":"%s","email":"%s@test.ma","password":"Password123","fullName":"Test",
                 "role":"%s","skills":%s}
                """.formatted(username, username, role, skillsJson);
        String json = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    private String postJson(String token, String url, String body, int expectedStatus) throws Exception {
        return mvc.perform(post(url).header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString();
    }

    private void patchJson(String token, String url, String body) throws Exception {
        mvc.perform(patch(url).header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }

    private static long id(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
