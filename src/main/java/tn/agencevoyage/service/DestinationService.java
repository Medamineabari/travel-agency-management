package tn.agencevoyage.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.agencevoyage.dto.DestinationRequest;
import tn.agencevoyage.exception.NotFoundException;
import tn.agencevoyage.model.Destination;
import tn.agencevoyage.repository.DestinationRepository;

import java.util.List;

@Service
@Transactional
public class DestinationService {
    private final DestinationRepository repository;

    public DestinationService(DestinationRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Destination> lister() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Destination obtenir(Long id) { return repository.findById(id).orElseThrow(() -> introuvable(id)); }

    public Destination creer(DestinationRequest request) {
        Destination destination = new Destination();
        appliquer(destination, request);
        return repository.save(destination);
    }

    public Destination modifier(Long id, DestinationRequest request) {
        Destination destination = obtenir(id);
        appliquer(destination, request);
        return repository.save(destination);
    }

    public void supprimer(Long id) { repository.delete(obtenir(id)); }

    private void appliquer(Destination destination, DestinationRequest request) {
        destination.setNom(request.nom());
        destination.setPays(request.pays());
        destination.setDescription(request.description());
        destination.setPrixBase(request.prixBase());
    }

    private NotFoundException introuvable(Long id) { return new NotFoundException("Destination " + id + " introuvable."); }
}
