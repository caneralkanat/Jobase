package com.jobase.service;

import com.jobase.dto.JobResponse;
import com.jobase.model.Job;
import com.jobase.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;

    public List<Job> getAllJobs() {
        return jobRepository.findByIsActiveTrue();
    }

    public List<Job> searchByKeyword(String keyword) {
        return jobRepository.searchByKeyword(keyword);
    }

    private JobResponse mapToResponse(Object[] row) {
        return new JobResponse(
                ((Number) row[0]).intValue(), // id
                (String) row[2], // title
                (String) row[3], // description
                (String) row[4], // location
                (String) row[5], // job_type
                row[6] != null ? new BigDecimal(row[6].toString()) : null, // salary_min
                row[7] != null ? new BigDecimal(row[7].toString()) : null, // salary_max
                row[8] != null ? getTags(row[8]) : null, // tags
                null, // requirements
                (Boolean) row[10], // is_active
                null, // posted_at
                (String) row[row.length - 1] // company_name (last column)
        );
    }

    private List<String> getTags(Object arrayObj) {
    try {
        if (arrayObj instanceof String[]) {
            return java.util.Arrays.asList((String[]) arrayObj);
        } else if (arrayObj instanceof java.sql.Array) {
            return java.util.Arrays.asList((String[]) ((java.sql.Array) arrayObj).getArray());
        }
        return null;
    } catch (java.sql.SQLException e) {
        return null;
    }
}

    public List<JobResponse> getAllJobsWithCompany() {
        return jobRepository.findAllWithCompany()
                .stream()
                .map(this::mapToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<JobResponse> searchByKeywordWithCompany(String keyword) {
        return jobRepository.searchByKeywordWithCompany(keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Job> searchBySimilarity(float[] embedding, int limit) {
        String vectorString = Arrays.toString(embedding);
        return jobRepository.searchBySimilarity(vectorString, limit);
    }

    public List<Job> hybridSearch(String keyword, float[] embedding, int limit) {
        String vectorString = Arrays.toString(embedding);
        return jobRepository.hybridSearch(keyword, vectorString, limit);
    }
}