package com.example.Campusfix;

import com.example.Campusfix.model.Issue;
import com.example.Campusfix.repository.IssueRepository;
import com.example.Campusfix.service.IssueService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class IssueDatabaseIntegrationTests {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private IssueService issueService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void insertIssueSetsIdDefaultStatusAndCreatedAt() {
        Issue issue = new Issue(
                "Broken Lab Projector",
                "Projector in Room 302 does not power on.",
                "Classroom",
                "High",
                "Test Student"
        );
        issue.setStatus(null);

        Issue saved = issueService.saveIssue(issue);
        entityManager.flush();
        entityManager.clear();

        Issue reloaded = issueRepository.findById(saved.getId()).orElseThrow();
        assertNotNull(reloaded.getId());
        assertEquals("Broken Lab Projector", reloaded.getTitle());
        assertEquals("Open", reloaded.getStatus());
        assertNotNull(reloaded.getCreatedAt());
    }

    @Test
    void retrieveAllIssuesOrderedByCreatedAtDescAndFilterQueries() {
        Issue older = new Issue("Older Water Leak", "Pipe leak near block A", "Water Supply", "Medium", "Alice");
        older.setCreatedAt(LocalDateTime.now().minusHours(2));
        Issue newer = new Issue("Newer Wi-Fi Outage", "No signal in library", "Network", "High", "Bob");
        newer.setCreatedAt(LocalDateTime.now().minusMinutes(5));

        issueRepository.save(older);
        issueRepository.save(newer);
        entityManager.flush();
        entityManager.clear();

        List<Issue> allOrdered = issueService.getAllIssues();
        assertFalse(allOrdered.isEmpty());
        int newerIndex = -1;
        int olderIndex = -1;
        for (int i = 0; i < allOrdered.size(); i++) {
            if (allOrdered.get(i).getId().equals(newer.getId())) {
                newerIndex = i;
            } else if (allOrdered.get(i).getId().equals(older.getId())) {
                olderIndex = i;
            }
        }
        assertTrue(newerIndex >= 0 && olderIndex >= 0 && newerIndex < olderIndex);

        List<Issue> networkIssues = issueRepository.findByCategory("Network");
        assertTrue(networkIssues.stream().anyMatch(i -> i.getId().equals(newer.getId())));

        List<Issue> openIssues = issueRepository.findByStatus("Open");
        assertTrue(openIssues.stream().anyMatch(i -> i.getId().equals(newer.getId())));
    }

    @Test
    void updateIssueStatusPersistsInDatabase() {
        Issue saved = issueService.saveIssue(
                new Issue("Flickering Tube Light", "Hallway light flickers constantly", "Electrical", "Low", "Charlie")
        );
        entityManager.flush();

        Issue updated = issueService.updateIssueStatus(saved.getId(), "In Progress");
        entityManager.flush();
        entityManager.clear();

        Issue reloaded = issueRepository.findById(updated.getId()).orElseThrow();
        assertEquals("In Progress", reloaded.getStatus());
    }

    @Test
    void updateStatusThrowsClearErrorsOnMissingIdOrBlankStatus() {
        assertThrows(NoSuchElementException.class, () -> issueService.updateIssueStatus(-999L, "Resolved"));
        assertThrows(IllegalArgumentException.class, () -> issueService.updateIssueStatus(1L, "   "));
    }
}
