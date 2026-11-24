package it.officina.service;

import it.officina.persistence.entity.Ingresso;
import it.officina.persistence.entity.Proprietario;
import it.officina.persistence.entity.Veicolo;
import it.officina.persistence.repository.IngressoRepository;
import it.officina.persistence.repository.ProprietarioRepository;
import it.officina.persistence.repository.VeicoloRepository;
import it.officina.service.model.NuovoVeicoloRequest;
import it.officina.service.model.Result;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class IngressoService {

    private final IngressoRepository ingressoRepository;
    private final VeicoloRepository veicoloRepository;
    private final ProprietarioRepository proprietarioRepository;

    public IngressoService(
            IngressoRepository ingressoRepository,
            VeicoloRepository veicoloRepository,
            ProprietarioRepository proprietarioRepository
    ) {
        this.ingressoRepository = ingressoRepository;
        this.veicoloRepository = veicoloRepository;
        this.proprietarioRepository = proprietarioRepository;
    }

    // NUOVO VEICOLO

    @Transactional
    public Result registraArrivo(NuovoVeicoloRequest richiesta) {
        if (richiesta.getTarga() == null || richiesta.getTarga().isBlank()) {
            return Result.error("La targa è obbligatoria");
        }
        if (richiesta.getNome() == null || richiesta.getNome().isBlank()
                || richiesta.getCognome() == null || richiesta.getCognome().isBlank()) {
            return Result.error("Nome e cognome del proprietario sono obbligatori");
        }

        String targa = richiesta.getTarga().trim().toUpperCase();
        Veicolo veicolo = veicoloRepository.findByTarga(targa).orElse(null);

        if (veicolo == null) {
            // veicolo mai visto: crea con proprietario
            Proprietario proprietario = new Proprietario();
            proprietario.setNome(richiesta.getNome());
            proprietario.setCognome(richiesta.getCognome());
            proprietario.setTelefono(richiesta.getTelefono());
            proprietario.setEmail(richiesta.getEmail());
            proprietarioRepository.persist(proprietario);

            veicolo = new Veicolo();
            veicolo.setTarga(targa);
            veicolo.setMarca(richiesta.getMarca());
            veicolo.setModello(richiesta.getModello());
            veicolo.setProprietario(proprietario);
            veicoloRepository.persist(veicolo);
        } else if (ingressoRepository.esistePresente(veicolo.getId())) {
            return Result.error("Il veicolo è già presente in officina");
        }

        // ingresso automatico con ARRIVATO
        Ingresso ingresso = new Ingresso();
        ingresso.setVeicolo(veicolo);
        ingresso.setDataIngresso(LocalDate.now());
        ingresso.setStato("ARRIVATO");
        ingressoRepository.persist(ingresso);

        return Result.success();
    }

    // MODIFICA STATO

    @Transactional
    public Result cambiaStato(Long ingressoId, String nuovoStato) {
        List<String> statiValidi = List.of("ARRIVATO", "ACCETTATO", "IN_LAVORAZIONE", "PRONTO", "RITIRATO");

        if (nuovoStato == null || !statiValidi.contains(nuovoStato.trim().toUpperCase())) {
            return Result.error("Stato non valido");
        }
        nuovoStato = nuovoStato.trim().toUpperCase();

        Ingresso ingresso = ingressoRepository.findById(ingressoId);
        if (ingresso == null) {
            return Result.error("Ingresso non trovato");
        }
        if (ingresso.getStato().equals("RITIRATO")) {
            return Result.error("Il veicolo è già stato ritirato");
        }

        ingresso.setStato(nuovoStato);

        // aggiorna date in base alla modifica dello stato
        LocalDate oggi = LocalDate.now();
        if (nuovoStato.equals("IN_LAVORAZIONE")) {
            ingresso.setDataInizioLavorazione(oggi);
        }
        if (nuovoStato.equals("PRONTO")) {
            ingresso.setDataFineLavorazione(oggi);
        }
        if (nuovoStato.equals("RITIRATO")) {
            ingresso.setDataRitiro(oggi);
        }

        return Result.success();
    }

    // CONSULTAZIONI

    // veicoli in officina ora
    public List<Ingresso> presentiOggi() {
        return ingressoRepository.findPresenti();
    }

    // veicoli in officina una data specifica
    public List<Ingresso> presentiAlGiorno(LocalDate giorno) {
        return ingressoRepository.findPresentiAlGiorno(giorno);
    }

    // tutti gli ingressi di un veicolo, ordine dal più recente
    public List<Ingresso> storico(String targa) {
        return ingressoRepository.findStorico(targa.trim().toUpperCase());
    }
}