package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.PassagemPosto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PassagemPostoRepository extends JpaRepository<PassagemPosto, Integer> {

    // Linha ao vivo: motor que está em cada posto agora
    List<PassagemPosto> findByDataSaidaIsNullOrderByPostoOrdemAsc();

    // Motores que passaram pelo posto
    List<PassagemPosto> findByPosto_IdOrderByDataEntradaDesc(Integer idPosto);

    // Caminho do motor na linha e quem trabalhou nele
    List<PassagemPosto> findByMotor_IdOrderByPostoOrdemAsc(Integer idMotor);

    // Motores trabalhados pelo operador
    List<PassagemPosto> findByOperador_IdOrderByDataEntradaDesc(Integer idOperador);

    // Passagens de um turno de trabalho
    List<PassagemPosto> findByTurnoTrabalho_IdOrderByDataEntradaAsc(Integer idTurnoTrabalho);

    // RN03: o posto já tem um motor?
    boolean existsByPosto_IdAndDataSaidaIsNull(Integer idPosto);

    // Última passagem do motor (o posto mais adiante na linha)
    Optional<PassagemPosto> findFirstByMotor_IdOrderByPostoOrdemDesc(Integer idMotor);
}
