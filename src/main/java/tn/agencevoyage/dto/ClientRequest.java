package tn.agencevoyage.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record ClientRequest(@NotBlank String nom, @NotBlank String prenom,
                            @Email @NotBlank String email, String telephone,
                            LocalDate dateInscription) {}
