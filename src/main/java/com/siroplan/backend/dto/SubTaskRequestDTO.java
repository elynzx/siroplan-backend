package com.siroplan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubTaskRequestDTO {

    @NotBlank(message = "Description is required")
    @Size(max = 255)
    private String description;

    private boolean completed;
}