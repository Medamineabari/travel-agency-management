package tn.agencevoyage.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.agencevoyage.dto.AgenceRequest;
import tn.agencevoyage.exception.NotFoundException;
import tn.agencevoyage.model.Agence;
import tn.agencevoyage.repository.AgenceRepository;

import java.util.List;

@Service
@Transactional
public class AgenceService {
    private final AgenceRepository repository;

    public AgenceService(AgenceRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Agence> lister() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Agence obtenir(Long id) { return repository.findById(id).orElseThrow(() -> introuvable(id)); }

    public Agence creer(AgenceRequest request) {
        Agence agence = new Agence();
        appliquer(agence, request);
        return repository.save(agence);
    }

    public Agence modifier(Long id, AgenceRequest request) {
        Agence agence = obtenir(id);
        appliquer(agence, request);
        return repository.save(agence);
    }

    public void supprimer(Long id) { repository.delete(obtenir(id)); }

    private void appliquer(Agence agence, AgenceRequest request) {
        agence.setNom(request.nom());
        agence.setAdresse(request.adresse());
        agence.setEmail(request.email());
        agence.setTelephone(request.telephone());
    }

    private NotFoundException introuvable(Long id) { return new NotFoundException("Agence " + id + " introuvable."); }
}
