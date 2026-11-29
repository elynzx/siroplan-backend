package com.siroplan.backend.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubTaskResponseDTO {
    private UUID id;
    private String description;
    private boolean completed;
}