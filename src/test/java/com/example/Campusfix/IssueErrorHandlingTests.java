package com.example.Campusfix;

import com.example.Campusfix.controller.IssueController;
import com.example.Campusfix.controller.IssueRestController;
import com.example.Campusfix.model.Issue;
import com.example.Campusfix.service.IssueService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class IssueErrorHandlingTests {

    @Test
    void mvcControllerHandlesDatabaseErrorsGracefully() {
        IssueService failingService = Mockito.mock(IssueService.class);
        when(failingService.saveIssue(any(Issue.class)))
                .thenThrow(new DataAccessResourceFailureException("Connection refused"));
        when(failingService.getAllIssues())
                .thenThrow(new DataAccessResourceFailureException("Connection refused"));

        IssueController controller = new IssueController(failingService);

        Issue issue = new Issue("Title", "Desc", "Classroom", "High", "Alex");
        Model reportModel = new ConcurrentModel();
        String reportView = controller.submitReportIssue(
                issue,
                new BeanPropertyBindingResult(issue, "issue"),
                reportModel,
                new RedirectAttributesModelMap()
        );
        assertEquals("report_issue", reportView);
        assertNotNull(reportModel.getAttribute("errorMessage"));

        Model dashboardModel = new ConcurrentModel();
        String dashboardView = controller.showDashboard(dashboardModel);
        assertEquals("dashboard", dashboardView);
        assertNotNull(dashboardModel.getAttribute("errorMessage"));
        assertEquals(0L, dashboardModel.getAttribute("totalCount"));
    }

    @Test
    void restControllerHandlesMissingAndDatabaseErrors() {
        IssueService failingService = Mockito.mock(IssueService.class);
        IssueRestController restController = new IssueRestController(failingService);

        ResponseEntity<Map<String, String>> notFound = restController.handleNotFound(
                new NoSuchElementException("Issue not found with id: 42")
        );
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertEquals("Issue not found with id: 42", notFound.getBody().get("error"));

        ResponseEntity<Map<String, String>> dbError = restController.handleDatabaseError(
                new DataAccessResourceFailureException("DB down")
        );
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, dbError.getStatusCode());
        assertTrue(dbError.getBody().containsKey("error"));
    }
}
