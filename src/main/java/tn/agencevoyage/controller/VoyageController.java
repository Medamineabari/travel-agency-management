package tn.agencevoyage.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.agencevoyage.dto.VoyageRequest;
import tn.agencevoyage.model.Voyage;
import tn.agencevoyage.service.VoyageService;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/voyages")
public class VoyageController {
    private final VoyageService service;

    public VoyageController(VoyageService service) { this.service = service; }

    @GetMapping
    public List<Voyage> lister(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDepartApres) {
        return dateDepartApres == null ? service.lister() : service.aPartirDe(dateDepartApres);
    }

    @GetMapping("/{id}")
    public Voyage obtenir(@PathVariable Long id) { return service.obtenir(id); }

    @GetMapping("/destination/{destinationId}")
    public List<Voyage> parDestination(@PathVariable Long destinationId) {
        return service.parDestination(destinationId);
    }

    @PostMapping
    public ResponseEntity<Voyage> creer(@Valid @RequestBody VoyageRequest request) {
        Voyage voyage = service.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(voyage.getId()).toUri();
        return ResponseEntity.created(location).body(voyage);
    }

    @PutMapping("/{id}")
    public Voyage modifier(@PathVariable Long id, @Valid @RequestBody VoyageRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
