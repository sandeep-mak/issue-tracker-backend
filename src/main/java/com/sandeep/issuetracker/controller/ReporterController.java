
package com.sandeep.issuetracker.controller;

import com.sandeep.issuetracker.model.Reporter;
import com.sandeep.issuetracker.repository.springdatajpa.ReporterRepository;
import org.springframework.web.bind.annotation.*;

    import java.util.List;

@RestController
@RequestMapping("/api/reporters")
public class ReporterController {

    private final ReporterRepository reporterRepository;

    public ReporterController(ReporterRepository reporterRepository) {
        this.reporterRepository = reporterRepository;
    }

    @GetMapping
    public List<Reporter> getAllReporters() {
        return reporterRepository.findAll();
    }

    @PostMapping
    public Reporter createReporter(@RequestBody Reporter reporter) {
        return reporterRepository.save(reporter);
    }
}
