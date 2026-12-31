package com.example.Campusfix.controller;

import com.example.Campusfix.model.Issue;
import com.example.Campusfix.service.IssueService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

/**
 * Spring MVC controller handling issue reporting, dashboard, and admin views.
 */
@Controller
public class IssueController {

    private static final Logger log = LoggerFactory.getLogger(IssueController.class);

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping("/report-issue")
    public String showReportIssueForm(Model model) {
        if (!model.containsAttribute("issue")) {
            model.addAttribute("issue", new Issue());
        }
        return "report_issue";
    }

    @PostMapping("/report-issue")
    public String submitReportIssue(
            @Valid @ModelAttribute("issue") Issue issue,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "Please fill in all required fields.");
            return "report_issue";
        }

        try {
            issueService.saveIssue(issue);
            redirectAttributes.addFlashAttribute("successMessage", "Issue submitted successfully!");
            return "redirect:/report-issue";
        } catch (DataAccessException ex) {
            log.error("Database error while saving reported issue", ex);
            model.addAttribute(
                    "errorMessage",
                    "Unable to save the issue due to a database error. Please try again later."
            );
            return "report_issue";
        }
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        populateIssuesModel(model);
        return "dashboard";
    }

    @GetMapping("/admin")
    public String showAdminDashboard(Model model) {
        populateIssuesModel(model);
        return "admin";
    }

    private void populateIssuesModel(Model model) {
        try {
            List<Issue> issues = issueService.getAllIssues();
            IssueService.IssueStats stats = issueService.computeStats(issues);
            model.addAttribute("issues", issues);
            model.addAttribute("totalCount", stats.total());
            model.addAttribute("pendingCount", stats.pending());
            model.addAttribute("progressCount", stats.inProgress());
            model.addAttribute("resolvedCount", stats.resolved());
        } catch (DataAccessException ex) {
            log.error("Database error while loading issues", ex);
            model.addAttribute("issues", Collections.emptyList());
            model.addAttribute("totalCount", 0L);
            model.addAttribute("pendingCount", 0L);
            model.addAttribute("progressCount", 0L);
            model.addAttribute("resolvedCount", 0L);
            model.addAttribute("errorMessage", "Unable to load issues from the database.");
        }
    }
}
