package com.example.Campusfix;

import com.example.Campusfix.model.Issue;
import com.example.Campusfix.repository.IssueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class IssueControllerTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private IssueRepository issueRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void getReportIssueRendersFormPage() throws Exception {
        mockMvc.perform(get("/report-issue"))
                .andExpect(status().isOk())
                .andExpect(view().name("report_issue"))
                .andExpect(content().string(containsString("Report a Campus Issue")))
                .andExpect(content().string(containsString("action=\"/report-issue\"")));
    }

    @Test
    void postReportIssueSavesToDatabaseAndRedirectsWithFlashMessage() throws Exception {
        String uniqueTitle = "Test Classroom AC Issue " + System.nanoTime();

        MvcResult result = mockMvc.perform(post("/report-issue")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("title", uniqueTitle)
                        .param("description", "AC unit leaking water inside Seminar Hall.")
                        .param("category", "Electrical")
                        .param("priority", "High")
                        .param("reporterName", "Prakash"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/report-issue"))
                .andExpect(flash().attribute("successMessage", "Issue submitted successfully!"))
                .andReturn();

        assertTrue(issueRepository.findAll().stream()
                .anyMatch(issue -> uniqueTitle.equals(issue.getTitle())
                        && "Open".equals(issue.getStatus())
                        && "Prakash".equals(issue.getReporterName())
                        && issue.getCreatedAt() != null));

        Object flashMessage = result.getFlashMap().get("successMessage");
        mockMvc.perform(get("/report-issue").flashAttr("successMessage", flashMessage))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Issue submitted successfully!")));
    }

    @Test
    void postReportIssueRejectsBlankFieldsWithoutSaving() throws Exception {
        long countBefore = issueRepository.count();

        mockMvc.perform(post("/report-issue")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("title", "")
                        .param("description", "")
                        .param("category", "")
                        .param("priority", "")
                        .param("reporterName", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("report_issue"))
                .andExpect(content().string(containsString("Please fill in all required fields.")));

        assertEquals(countBefore, issueRepository.count());
    }

    @Test
    void dashboardAndAdminPagesRenderDatabaseIssues() throws Exception {
        String uniqueTitle = "Dashboard Persistence Check " + System.nanoTime();
        Issue saved = issueRepository.save(new Issue(
                uniqueTitle,
                "Street light near hostel gate is off.",
                "Hostel",
                "Medium",
                "Kiran"
        ));

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(content().string(containsString(uniqueTitle)))
                .andExpect(content().string(containsString("Kiran")));

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin"))
                .andExpect(content().string(containsString(uniqueTitle)));

        mockMvc.perform(get("/api/issues"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(uniqueTitle)));

        mockMvc.perform(patch("/api/issues/{id}/status", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Resolved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Resolved"));
    }

    @Test
    void loginPageRendersCleanHtmlWithoutMarkdownFences() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(not(containsString("```"))));
    }
}
