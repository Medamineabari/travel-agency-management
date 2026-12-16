package tn.agencevoyage;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import tn.agencevoyage.model.*;
import tn.agencevoyage.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@SpringBootApplication
public class AgenceVoyageApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgenceVoyageApplication.class, args);
    }

    @Bean
    CommandLineRunner donneesInitiales(AgenceRepository agences, ClientRepository clients,
                                       DestinationRepository destinations, VoyageRepository voyages,
                                       ReservationRepository reservations) {
        return args -> {
            if (agences.count() > 0) return;

            Agence agence = new Agence();
            agence.setNom("Evasion Tunisie");
            agence.setAdresse("12 avenue Habib-Bourguiba, Tunis");
            agence.setEmail("contact@evasion.tn");
            agence.setTelephone("+216 71 123 456");
            agence = agences.save(agence);

            Destination djerba = new Destination();
            djerba.setNom("Djerba");
            djerba.setPays("Tunisie");
            djerba.setDescription("Séjour balnéaire sur l'île de Djerba.");
            djerba.setPrixBase(new BigDecimal("450.00"));
            djerba = destinations.save(djerba);

            Destination paris = new Destination();
            paris.setNom("Paris");
            paris.setPays("France");
            paris.setDescription("Découverte de la capitale française.");
            paris.setPrixBase(new BigDecimal("890.00"));
            paris = destinations.save(paris);

            Client client = new Client();
            client.setNom("Ben Ali");
            client.setPrenom("Amira");
            client.setEmail("amira.benali@example.tn");
            client.setTelephone("+216 98 456 789");
            client.setDateInscription(LocalDate.now());
            client = clients.save(client);

            Voyage voyage = new Voyage();
            voyage.setReference("VOY-2026-001");
            voyage.setTitre("Évasion à Djerba");
            voyage.setDateDepart(LocalDate.now().plusMonths(2));
            voyage.setDateRetour(LocalDate.now().plusMonths(2).plusDays(7));
            voyage.setPrix(new BigDecimal("520.00"));
            voyage.setCapacite(30);
            voyage.setAgence(agence);
            voyage.setDestination(djerba);
            voyage = voyages.save(voyage);

            Reservation reservation = new Reservation();
            reservation.setNumero("RES-2026-001");
            reservation.setDateReservation(LocalDate.now());
            reservation.setNombreVoyageurs(2);
            reservation.setStatut(StatutReservation.CONFIRMEE);
            reservation.setClient(client);
            reservation.setVoyage(voyage);
            reservations.save(reservation);
        };
    }
}
