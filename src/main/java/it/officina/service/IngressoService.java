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
            // veicolo mai visto: creo proprietario e veicolo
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

        // in ogni caso nasce un nuovo ingresso con stato ARRIVATO
        Ingresso ingresso = new Ingresso();
        ingresso.setVeicolo(veicolo);
        ingresso.setDataIngresso(LocalDate.now());
        ingresso.setStato("ARRIVATO");
        ingressoRepository.persist(ingresso);

        return Result.success();
    }
}