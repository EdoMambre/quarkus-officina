package it.officina.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "veicolo")
@Getter
@Setter
public class Veicolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String targa;
    private String marca;
    private String modello;

    @ManyToOne
    @JoinColumn(name = "proprietario_id")
    private Proprietario proprietario;
}