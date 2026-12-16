package tn.agencevoyage.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.agencevoyage.dto.DestinationRequest;
import tn.agencevoyage.model.Destination;
import tn.agencevoyage.service.DestinationService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/destinations")
public class DestinationController {
    private final DestinationService service;

    public DestinationController(DestinationService service) { this.service = service; }

    @GetMapping
    public List<Destination> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public Destination obtenir(@PathVariable Long id) { return service.obtenir(id); }

    @PostMapping
    public ResponseEntity<Destination> creer(@Valid @RequestBody DestinationRequest request) {
        Destination destination = service.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(destination.getId()).toUri();
        return ResponseEntity.created(location).body(destination);
    }

    @PutMapping("/{id}")
    public Destination modifier(@PathVariable Long id, @Valid @RequestBody DestinationRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
