package tn.agencevoyage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.agencevoyage.model.Agence;

public interface AgenceRepository extends JpaRepository<Agence, Long> {}
