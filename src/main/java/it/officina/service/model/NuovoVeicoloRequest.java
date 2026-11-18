package it.officina.service.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NuovoVeicoloRequest {

    private String targa;
    private String marca;
    private String modello;
    private String nome;
    private String cognome;
    private String telefono;
    private String email;
}