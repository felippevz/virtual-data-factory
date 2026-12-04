package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.MaquinaTipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaquinaTipoRepository extends JpaRepository<MaquinaTipo, Integer> {
}
