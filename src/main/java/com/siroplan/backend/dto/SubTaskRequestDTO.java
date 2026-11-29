package com.siroplan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubTaskRequestDTO {

    private UUID id;

    @NotBlank(message = "Description is required")
    @Size(max = 255)
    private String description;

    private boolean completed;
}