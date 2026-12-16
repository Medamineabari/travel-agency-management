package tn.agencevoyage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.agencevoyage.model.Destination;

public interface DestinationRepository extends JpaRepository<Destination, Long> {}
