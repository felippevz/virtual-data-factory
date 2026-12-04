package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.Operador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OperadorRepository extends JpaRepository<Operador, Integer> {
}
