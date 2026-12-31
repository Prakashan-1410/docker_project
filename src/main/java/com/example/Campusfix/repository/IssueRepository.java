package com.example.Campusfix.repository;

import com.example.Campusfix.model.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByStatus(String status);

    List<Issue> findByStatusIgnoreCase(String status);

    List<Issue> findByCategory(String category);

    List<Issue> findByCategoryIgnoreCase(String category);

    List<Issue> findByReporterName(String reporterName);

    List<Issue> findByPriority(String priority);

    List<Issue> findAllByOrderByCreatedAtDesc();

    List<Issue> findByStatusIgnoreCaseOrderByCreatedAtDesc(String status);

    List<Issue> findByCategoryIgnoreCaseOrderByCreatedAtDesc(String category);
}
