package tn.agencevoyage.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.agencevoyage.dto.ReservationRequest;
import tn.agencevoyage.exception.ConflictException;
import tn.agencevoyage.exception.NotFoundException;
import tn.agencevoyage.model.*;
import tn.agencevoyage.repository.ClientRepository;
import tn.agencevoyage.repository.ReservationRepository;
import tn.agencevoyage.repository.VoyageRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ReservationService {
    private final ReservationRepository reservations;
    private final ClientRepository clients;
    private final VoyageRepository voyages;

    public ReservationService(ReservationRepository reservations, ClientRepository clients, VoyageRepository voyages) {
        this.reservations = reservations;
        this.clients = clients;
        this.voyages = voyages;
    }

    @Transactional(readOnly = true)
    public List<Reservation> lister() { return reservations.findAll(); }

    @Transactional(readOnly = true)
    public Reservation obtenir(Long id) {
        return reservations.findById(id).orElseThrow(() -> introuvable(id));
    }

    @Transactional(readOnly = true)
    public List<Reservation> parClient(Long clientId) {
        if (!clients.existsById(clientId)) throw new NotFoundException("Client " + clientId + " introuvable.");
        return reservations.findByClientId(clientId);
    }

    @Transactional(readOnly = true)
    public List<Reservation> parVoyage(Long voyageId) {
        if (!voyages.existsById(voyageId)) throw new NotFoundException("Voyage " + voyageId + " introuvable.");
        return reservations.findByVoyageId(voyageId);
    }

    public Reservation creer(ReservationRequest request) {
        Reservation reservation = new Reservation();
        reservation.setDateReservation(LocalDate.now());
        appliquer(reservation, request, null);
        return reservations.save(reservation);
    }

    public Reservation modifier(Long id, ReservationRequest request) {
        Reservation reservation = obtenir(id);
        appliquer(reservation, request, id);
        return reservations.save(reservation);
    }

    public void supprimer(Long id) { reservations.delete(obtenir(id)); }

    private void appliquer(Reservation reservation, ReservationRequest request, Long reservationId) {
        Client client = clients.findById(request.clientId())
                .orElseThrow(() -> new NotFoundException("Client " + request.clientId() + " introuvable."));
        Voyage voyage = voyages.findByIdForUpdate(request.voyageId())
                .orElseThrow(() -> new NotFoundException("Voyage " + request.voyageId() + " introuvable."));

        if (request.statut() == StatutReservation.CONFIRMEE) {
            long placesOccupees = reservations.sumVoyageursByVoyageIdAndStatut(
                    voyage.getId(), StatutReservation.CONFIRMEE);
            if (reservationId != null && reservation.getStatut() == StatutReservation.CONFIRMEE
                    && reservation.getVoyage().getId().equals(voyage.getId())) {
                placesOccupees -= reservation.getNombreVoyageurs();
            }
            if (placesOccupees + request.nombreVoyageurs() > voyage.getCapacite()) {
                throw new ConflictException("Le nombre de places demandé dépasse la capacité disponible du voyage.");
            }
        }

        reservation.setNumero(request.numero());
        reservation.setNombreVoyageurs(request.nombreVoyageurs());
        reservation.setStatut(request.statut());
        reservation.setClient(client);
        reservation.setVoyage(voyage);
    }

    private NotFoundException introuvable(Long id) { return new NotFoundException("Réservation " + id + " introuvable."); }
}
