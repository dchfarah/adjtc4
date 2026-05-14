package br.com.fiap.adjtc4.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record FeedbackRequestDTO(

        @NotBlank(message = "Description is required")
        String description,

        @Min(value = 0, message = "Rating must be at least 0")
        @Max(value = 10, message = "Rating cannot exceed 10")
        int rating
) {}