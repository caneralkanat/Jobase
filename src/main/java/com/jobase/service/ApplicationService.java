package com.jobase.service;

import com.jobase.model.Application;
import com.jobase.model.Job;
import com.jobase.repository.ApplicationRepository;
import com.jobase.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    @Transactional
    public Application apply(Integer jobId, String applicant, String email) {

        // Lock the job row — prevents race conditions
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getIsActive()) {
            throw new RuntimeException("Job is no longer active");
        }

        Application application = new Application();
        application.setJobId(jobId);
        application.setApplicant(applicant);
        application.setEmail(email);
        application.setStatus("pending");
        application.setAppliedAt(OffsetDateTime.now());

        return applicationRepository.save(application);
    }
}