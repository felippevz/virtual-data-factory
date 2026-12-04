package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.RegistroProducao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistroProducaoRepository extends JpaRepository<RegistroProducao, Integer> {

    // Leituras de sensores do posto
    List<RegistroProducao> findByPosto_IdOrderByDataHoraDesc(Integer idPosto);

    // Última leitura de sensores do posto
    Optional<RegistroProducao> findFirstByPosto_IdOrderByDataHoraDesc(Integer idPosto);
}
