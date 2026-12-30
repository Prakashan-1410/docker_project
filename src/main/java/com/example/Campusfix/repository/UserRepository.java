package com.example.Campusfix.repository;

import com.example.Campusfix.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
