package com.jobase.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class JobResponse {
    private Integer id;
    private String title;
    private String description;
    private String location;
    private String jobType;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private List<String> tags;
    private Map<String, Object> requirements;
    private Boolean isActive;
    private OffsetDateTime postedAt;
    private String companyName;
}