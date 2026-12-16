package tn.agencevoyage.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AgenceRequest(@NotBlank String nom, @NotBlank String adresse,
                            @Email @NotBlank String email, String telephone) {}
