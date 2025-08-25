package com.sandeep.issuetracker.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Reporter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;

    @OneToMany(mappedBy = "reporter")
    private List<Issue> issues;

    // Getters & Setters
}
