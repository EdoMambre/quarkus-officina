package it.officina.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "ingresso")
@Getter
@Setter
public class Ingresso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "veicolo_id")
    private Veicolo veicolo;

    @Column(name = "data_ingresso")
    private LocalDate dataIngresso;

    // ARRIVATO, ACCETTATO, IN_LAVORAZIONE, PRONTO, RITIRATO
    private String stato = "ARRIVATO";

    @Column(name = "data_inizio_lavorazione")
    private LocalDate dataInizioLavorazione;

    @Column(name = "data_fine_lavorazione")
    private LocalDate dataFineLavorazione;

    @Column(name = "data_ritiro")
    private LocalDate dataRitiro;
}