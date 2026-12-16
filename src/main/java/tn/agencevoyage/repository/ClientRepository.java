package tn.agencevoyage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.agencevoyage.model.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {}
