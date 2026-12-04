package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.TipoDefeito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoDefeitoRepository extends JpaRepository<TipoDefeito, Integer> {
}
