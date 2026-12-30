package com.example.Campusfix.repository;

import com.example.Campusfix.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository
        extends JpaRepository<Complaint, Long> {
}