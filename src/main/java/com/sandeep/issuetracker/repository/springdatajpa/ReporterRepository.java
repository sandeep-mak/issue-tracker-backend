package com.sandeep.issuetracker.repository.springdatajpa;

import com.sandeep.issuetracker.model.Reporter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReporterRepository extends JpaRepository<Reporter, Long> {
}
