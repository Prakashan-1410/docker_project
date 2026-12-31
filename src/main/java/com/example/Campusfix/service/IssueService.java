package com.example.Campusfix.service;

import com.example.Campusfix.model.Issue;
import com.example.Campusfix.repository.IssueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Service layer for managing campus issues and computing dashboard statistics.
 */
@Service
public class IssueService {

    private static final Map<String, String> CANONICAL_STATUSES = Map.of(
            "open", "Open",
            "pending", "Pending",
            "in progress", "In Progress",
            "resolved", "Resolved"
    );

    private final IssueRepository issueRepository;

    public IssueService(IssueRepository issueRepository) {
        this.issueRepository = issueRepository;
    }

    /**
     * Normalizes fields and persists a newly reported issue.
     */
    @Transactional
    public Issue saveIssue(Issue issue) {
        if (issue == null) {
            throw new IllegalArgumentException("Issue payload must not be null.");
        }
        issue.setTitle(trimToNull(issue.getTitle()));
        issue.setDescription(trimToNull(issue.getDescription()));
        issue.setCategory(trimToNull(issue.getCategory()));
        issue.setPriority(trimToNull(issue.getPriority()));
        issue.setReporterName(trimToNull(issue.getReporterName()));

        String normalizedStatus = normalizeStatusOrDefault(issue.getStatus());
        issue.setStatus(normalizedStatus);

        return issueRepository.save(issue);
    }

    /**
     * Returns all issues ordered with the most recent first.
     */
    @Transactional(readOnly = true)
    public List<Issue> getAllIssues() {
        return issueRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Returns issues matching the given status ordered newest first.
     */
    @Transactional(readOnly = true)
    public List<Issue> getIssuesByStatus(String status) {
        return issueRepository.findByStatusIgnoreCaseOrderByCreatedAtDesc(status);
    }

    /**
     * Returns issues matching the given category ordered newest first.
     */
    @Transactional(readOnly = true)
    public List<Issue> getIssuesByCategory(String category) {
        return issueRepository.findByCategoryIgnoreCaseOrderByCreatedAtDesc(category);
    }

    /**
     * Updates the status of an existing issue.
     */
    @Transactional
    public Issue updateIssueStatus(Long id, String status) {
        if (id == null) {
            throw new IllegalArgumentException("Issue ID must not be null.");
        }
        String trimmedStatus = trimToNull(status);
        if (trimmedStatus == null) {
            throw new IllegalArgumentException("Status must not be empty.");
        }
        if (trimmedStatus.length() > 50) {
            throw new IllegalArgumentException("Status must not exceed 50 characters.");
        }

        Issue existing = issueRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Issue not found with id: " + id));

        existing.setStatus(normalizeStatus(trimmedStatus));
        return issueRepository.save(existing);
    }

    /**
     * Computes summary counts for the dashboard and admin views.
     */
    public IssueStats computeStats(List<Issue> issues) {
        long total = issues.size();
        long pending = 0;
        long inProgress = 0;
        long resolved = 0;

        for (Issue issue : issues) {
            String status = issue.getStatus() == null
                    ? "open"
                    : issue.getStatus().trim().toLowerCase(Locale.ROOT);
            switch (status) {
                case "in progress" -> inProgress++;
                case "resolved" -> resolved++;
                default -> pending++;
            }
        }

        return new IssueStats(total, pending, inProgress, resolved);
    }

    private static String normalizeStatusOrDefault(String status) {
        String trimmed = trimToNull(status);
        return trimmed == null ? "Open" : normalizeStatus(trimmed);
    }

    private static String normalizeStatus(String status) {
        return CANONICAL_STATUSES.getOrDefault(status.toLowerCase(Locale.ROOT), status);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public record IssueStats(long total, long pending, long inProgress, long resolved) {
    }
}
