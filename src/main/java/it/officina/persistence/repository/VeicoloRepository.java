package it.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.officina.persistence.entity.Veicolo;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
public class VeicoloRepository implements PanacheRepositoryBase<Veicolo, Long> {

    public Optional<Veicolo> findByTarga(String targa) {
        return find("targa", targa).firstResultOptional();
    }
}