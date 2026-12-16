package tn.agencevoyage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.agencevoyage.model.StatutReservation;

public record ReservationRequest(@NotBlank String numero, @NotNull @Positive Integer nombreVoyageurs,
                                 @NotNull StatutReservation statut, @NotNull Long clientId,
                                 @NotNull Long voyageId) {}
