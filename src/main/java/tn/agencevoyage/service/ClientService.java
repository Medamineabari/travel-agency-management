package tn.agencevoyage.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.agencevoyage.dto.ClientRequest;
import tn.agencevoyage.exception.NotFoundException;
import tn.agencevoyage.model.Client;
import tn.agencevoyage.repository.ClientRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ClientService {
    private final ClientRepository repository;

    public ClientService(ClientRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Client> lister() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Client obtenir(Long id) { return repository.findById(id).orElseThrow(() -> introuvable(id)); }

    public Client creer(ClientRequest request) {
        Client client = new Client();
        appliquer(client, request);
        return repository.save(client);
    }

    public Client modifier(Long id, ClientRequest request) {
        Client client = obtenir(id);
        appliquer(client, request);
        return repository.save(client);
    }

    public void supprimer(Long id) { repository.delete(obtenir(id)); }

    private void appliquer(Client client, ClientRequest request) {
        client.setNom(request.nom());
        client.setPrenom(request.prenom());
        client.setEmail(request.email());
        client.setTelephone(request.telephone());
        client.setDateInscription(request.dateInscription() == null ? LocalDate.now() : request.dateInscription());
    }

    private NotFoundException introuvable(Long id) { return new NotFoundException("Client " + id + " introuvable."); }
}
