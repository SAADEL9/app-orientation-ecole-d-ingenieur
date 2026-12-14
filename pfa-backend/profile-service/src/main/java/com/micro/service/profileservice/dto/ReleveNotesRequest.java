package com.micro.service.profileservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ReleveNotesRequest(
        @NotBlank @Size(max = 50) String anneeScolaire,
        @Size(max = 50) String filiereCode,
        @NotEmpty List<@NotNull @Valid NoteMatiereRequest> notes
) {
    /** Compatibilité avec les anciens clients qui ne connaissent pas la filière. */
    public ReleveNotesRequest(String anneeScolaire, List<NoteMatiereRequest> notes) {
        this(anneeScolaire, null, notes);
    }
}
