package tn.agencevoyage.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.agencevoyage.dto.ClientRequest;
import tn.agencevoyage.model.Client;
import tn.agencevoyage.service.ClientService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientService service;

    public ClientController(ClientService service) { this.service = service; }

    @GetMapping
    public List<Client> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public Client obtenir(@PathVariable Long id) { return service.obtenir(id); }

    @PostMapping
    public ResponseEntity<Client> creer(@Valid @RequestBody ClientRequest request) {
        Client client = service.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(client.getId()).toUri();
        return ResponseEntity.created(location).body(client);
    }

    @PutMapping("/{id}")
    public Client modifier(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
