package tn.agencevoyage.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(unique = true)
    private String numero;
    private LocalDate dateReservation;
    @Positive
    private Integer nombreVoyageurs;
    @Enumerated(EnumType.STRING)
    private StatutReservation statut;
    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private Client client;
    @ManyToOne(optional = false)
    @JoinColumn(name = "voyage_id")
    private Voyage voyage;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDate dateReservation) { this.dateReservation = dateReservation; }
    public Integer getNombreVoyageurs() { return nombreVoyageurs; }
    public void setNombreVoyageurs(Integer nombreVoyageurs) { this.nombreVoyageurs = nombreVoyageurs; }
    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Voyage getVoyage() { return voyage; }
    public void setVoyage(Voyage voyage) { this.voyage = voyage; }
}
