package tn.agencevoyage.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.agencevoyage.dto.AgenceRequest;
import tn.agencevoyage.model.Agence;
import tn.agencevoyage.service.AgenceService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/agences")
public class AgenceController {
    private final AgenceService service;

    public AgenceController(AgenceService service) { this.service = service; }

    @GetMapping
    public List<Agence> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public Agence obtenir(@PathVariable Long id) { return service.obtenir(id); }

    @PostMapping
    public ResponseEntity<Agence> creer(@Valid @RequestBody AgenceRequest request) {
        Agence agence = service.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(agence.getId()).toUri();
        return ResponseEntity.created(location).body(agence);
    }

    @PutMapping("/{id}")
    public Agence modifier(@PathVariable Long id, @Valid @RequestBody AgenceRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
