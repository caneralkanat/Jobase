package com.jobase.controller;

import com.jobase.dto.JobResponse;
import com.jobase.model.Application;
import com.jobase.service.ApplicationService;
import com.jobase.service.JobService;
import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class JobController {

    private final JobService jobService;
    private final ApplicationService applicationService;

    // GET /api/jobs
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobsWithCompany());
    }

    @GetMapping("/search")
    public ResponseEntity<List<JobResponse>> searchByKeyword(
            @RequestParam String keyword) {
        return ResponseEntity.ok(jobService.searchByKeywordWithCompany(keyword));
    }

    // POST /api/jobs/{id}/apply
    @PostMapping("/{id}/apply")
    public ResponseEntity<Application> apply(
            @PathVariable Integer id,
            @RequestParam String applicant,
            @RequestParam String email) {

        Application application = applicationService.apply(id, applicant, email);
        return ResponseEntity.ok(application);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDuplicateApplication(DataIntegrityViolationException e) {
        String message = e.getMostSpecificCause().getMessage();

        if (message != null && message.contains("applications_job_id_email_key")) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("You have already applied to this job");
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Invalid request — data constraint violation");
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleNotFound(RuntimeException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }
}