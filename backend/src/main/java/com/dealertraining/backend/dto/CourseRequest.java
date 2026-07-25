package com.dealertraining.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseRequest {
    @NotBlank
    private String title;
    private String description;
    private String category;
    private Integer durationMinutes;
}
