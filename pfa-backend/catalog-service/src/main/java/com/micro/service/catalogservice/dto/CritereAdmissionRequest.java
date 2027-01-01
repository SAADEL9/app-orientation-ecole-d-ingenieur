package com.micro.service.catalogservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CritereAdmissionRequest(
        @DecimalMin(value = "0.0", message = "La moyenne minimale doit être comprise entre 0 et 20")
        @DecimalMax(value = "20.0", message = "La moyenne minimale doit être comprise entre 0 et 20")
        Double moyenneMin,

        @Size(max = 10, message = "10 matières clés au maximum")
        List<@NotBlank(message = "Une matière clé ne peut pas être vide")
             @Size(max = 60, message = "Une matière clé ne doit pas dépasser 60 caractères") String> matieresCle
) {
}
