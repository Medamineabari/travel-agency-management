package tn.agencevoyage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.agencevoyage.model.Voyage;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VoyageRepository extends JpaRepository<Voyage, Long> {
    List<Voyage> findByDestinationId(Long destinationId);
    List<Voyage> findByDateDepartGreaterThanEqual(LocalDate dateDepart);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Voyage v where v.id = :id")
    Optional<Voyage> findByIdForUpdate(@Param("id") Long id);
}
