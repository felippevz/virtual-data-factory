package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.StatusProducao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusProducaoRepository extends JpaRepository<StatusProducao, Integer> {
}
