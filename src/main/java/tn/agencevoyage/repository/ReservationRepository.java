package tn.agencevoyage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.agencevoyage.model.Reservation;
import tn.agencevoyage.model.StatutReservation;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClientId(Long clientId);
    List<Reservation> findByVoyageId(Long voyageId);
    long countByVoyageIdAndStatut(Long voyageId, StatutReservation statut);

    @Query("select coalesce(sum(r.nombreVoyageurs), 0) from Reservation r " +
            "where r.voyage.id = :voyageId and r.statut = :statut")
    long sumVoyageursByVoyageIdAndStatut(@Param("voyageId") Long voyageId,
                                         @Param("statut") StatutReservation statut);
}
