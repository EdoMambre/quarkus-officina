package it.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.officina.persistence.entity.Ingresso;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class IngressoRepository implements PanacheRepositoryBase<Ingresso, Long> {

    // tutti i veicoli non ritirati (presenti in officina)
    public List<Ingresso> findPresenti() {
        return list("stato <> ?1 order by dataIngresso", "RITIRATO");
    }

    // il veicolo ha già un ingresso aperto
    public boolean esistePresente(Long veicoloId) {
        return count("veicolo.id = ?1 and stato <> ?2", veicoloId, "RITIRATO") > 0;
    }

    // tutti gli ingressi di un veicolo, ordine dal più recente
    public List<Ingresso> findStorico(String targa) {
        return list("veicolo.targa = ?1 order by dataIngresso desc", targa);
    }

    // presente il giorno X: entrato entro quel giorno e non ancora ritirato (o ritirato dopo)
    public List<Ingresso> findPresentiAlGiorno(LocalDate giorno) {
        return list("dataIngresso <= ?1 and (dataRitiro is null or dataRitiro >= ?1)", giorno);
    }
}