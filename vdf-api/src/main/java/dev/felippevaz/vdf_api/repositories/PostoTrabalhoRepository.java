package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.PostoTrabalho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostoTrabalhoRepository extends JpaRepository<PostoTrabalho, Integer> {

    // Postos na ordem da linha
    List<PostoTrabalho> findAllByOrderByOrdemAsc();

    // Primeiro e último posto da linha
    Optional<PostoTrabalho> findFirstByOrderByOrdemAsc();

    Optional<PostoTrabalho> findFirstByOrderByOrdemDesc();

    // Próximo posto depois de uma ordem
    Optional<PostoTrabalho> findFirstByOrdemGreaterThanOrderByOrdemAsc(Integer ordem);
}
