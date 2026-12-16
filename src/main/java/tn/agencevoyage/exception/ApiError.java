package tn.agencevoyage.exception;

import java.time.Instant;
import java.util.Map;

public record ApiError(Instant horodatage, int statut, String erreur, String message,
                       String chemin, Map<String, String> details) {}
