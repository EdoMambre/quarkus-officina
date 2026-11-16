package it.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import it.officina.persistence.entity.Proprietario;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProprietarioRepository implements PanacheRepositoryBase<Proprietario, Long> {
}