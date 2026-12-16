package tn.agencevoyage.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.agencevoyage.dto.VoyageRequest;
import tn.agencevoyage.exception.ConflictException;
import tn.agencevoyage.exception.NotFoundException;
import tn.agencevoyage.model.Agence;
import tn.agencevoyage.model.Destination;
import tn.agencevoyage.model.StatutReservation;
import tn.agencevoyage.model.Voyage;
import tn.agencevoyage.repository.AgenceRepository;
import tn.agencevoyage.repository.DestinationRepository;
import tn.agencevoyage.repository.ReservationRepository;
import tn.agencevoyage.repository.VoyageRepository;

import java.util.List;

@Service
@Transactional
public class VoyageService {
    private final VoyageRepository voyages;
    private final AgenceRepository agences;
    private final DestinationRepository destinations;
    private final ReservationRepository reservations;

    public VoyageService(VoyageRepository voyages, AgenceRepository agences,
                         DestinationRepository destinations, ReservationRepository reservations) {
        this.voyages = voyages;
        this.agences = agences;
        this.destinations = destinations;
        this.reservations = reservations;
    }

    @Transactional(readOnly = true)
    public List<Voyage> lister() { return voyages.findAll(); }

    @Transactional(readOnly = true)
    public Voyage obtenir(Long id) { return voyages.findById(id).orElseThrow(() -> introuvable(id)); }

    @Transactional(readOnly = true)
    public List<Voyage> parDestination(Long destinationId) {
        verifierDestination(destinationId);
        return voyages.findByDestinationId(destinationId);
    }

    @Transactional(readOnly = true)
    public List<Voyage> aPartirDe(java.time.LocalDate date) {
        return voyages.findByDateDepartGreaterThanEqual(date);
    }

    public Voyage creer(VoyageRequest request) {
        verifierDates(request);
        Voyage voyage = new Voyage();
        appliquer(voyage, request);
        return voyages.save(voyage);
    }

    public Voyage modifier(Long id, VoyageRequest request) {
        verifierDates(request);
        Voyage voyage = voyages.findByIdForUpdate(id).orElseThrow(() -> introuvable(id));
        long placesReservees = reservations.sumVoyageursByVoyageIdAndStatut(id, StatutReservation.CONFIRMEE);
        if (request.capacite() < placesReservees) {
            throw new ConflictException("La capacité ne peut pas être inférieure au nombre de places déjà réservées.");
        }
        appliquer(voyage, request);
        return voyages.save(voyage);
    }

    public void supprimer(Long id) { voyages.delete(obtenir(id)); }

    private void appliquer(Voyage voyage, VoyageRequest request) {
        Agence agence = agences.findById(request.agenceId())
                .orElseThrow(() -> new NotFoundException("Agence " + request.agenceId() + " introuvable."));
        Destination destination = destinations.findById(request.destinationId())
                .orElseThrow(() -> new NotFoundException("Destination " + request.destinationId() + " introuvable."));
        voyage.setReference(request.reference());
        voyage.setTitre(request.titre());
        voyage.setDateDepart(request.dateDepart());
        voyage.setDateRetour(request.dateRetour());
        voyage.setPrix(request.prix());
        voyage.setCapacite(request.capacite());
        voyage.setAgence(agence);
        voyage.setDestination(destination);
    }

    private void verifierDestination(Long id) {
        if (!destinations.existsById(id)) throw new NotFoundException("Destination " + id + " introuvable.");
    }

    private void verifierDates(VoyageRequest request) {
        if (request.dateRetour().isBefore(request.dateDepart())) {
            throw new ConflictException("La date de retour doit être égale ou postérieure à la date de départ.");
        }
    }

    private NotFoundException introuvable(Long id) { return new NotFoundException("Voyage " + id + " introuvable."); }
}
