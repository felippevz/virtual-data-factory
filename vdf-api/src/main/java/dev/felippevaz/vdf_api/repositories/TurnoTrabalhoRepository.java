package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.TurnoTrabalho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TurnoTrabalhoRepository extends JpaRepository<TurnoTrabalho, Integer> {

    // Turno de trabalho em andamento (sem fim)
    Optional<TurnoTrabalho> findFirstByFimIsNullOrderByInicioDesc();
}
