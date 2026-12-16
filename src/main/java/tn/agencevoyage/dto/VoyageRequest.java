package tn.agencevoyage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VoyageRequest(@NotBlank String reference, @NotBlank String titre,
                            @NotNull LocalDate dateDepart, @NotNull LocalDate dateRetour,
                            @NotNull @Positive BigDecimal prix, @NotNull @Positive Integer capacite,
                            @NotNull Long agenceId, @NotNull Long destinationId) {}
