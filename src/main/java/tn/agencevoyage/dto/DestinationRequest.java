package tn.agencevoyage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record DestinationRequest(@NotBlank String nom, @NotBlank String pays,
                                 String description, @PositiveOrZero BigDecimal prixBase) {}
