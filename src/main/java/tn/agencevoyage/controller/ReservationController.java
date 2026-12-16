package tn.agencevoyage.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.agencevoyage.dto.ReservationRequest;
import tn.agencevoyage.model.Reservation;
import tn.agencevoyage.service.ReservationService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService service;

    public ReservationController(ReservationService service) { this.service = service; }

    @GetMapping
    public List<Reservation> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public Reservation obtenir(@PathVariable Long id) { return service.obtenir(id); }

    @GetMapping("/client/{clientId}")
    public List<Reservation> parClient(@PathVariable Long clientId) { return service.parClient(clientId); }

    @GetMapping("/voyage/{voyageId}")
    public List<Reservation> parVoyage(@PathVariable Long voyageId) { return service.parVoyage(voyageId); }

    @PostMapping
    public ResponseEntity<Reservation> creer(@Valid @RequestBody ReservationRequest request) {
        Reservation reservation = service.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(reservation.getId()).toUri();
        return ResponseEntity.created(location).body(reservation);
    }

    @PutMapping("/{id}")
    public Reservation modifier(@PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
