package com.sandeep.issuetracker.repository.springdatajpa;

import com.sandeep.issuetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
}
