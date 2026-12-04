package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.Defeito;
import dev.felippevaz.vdf_api.models.StatusMotor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DefeitoRepository extends JpaRepository<Defeito, Integer> {

    // Defeitos ainda não sanados
    List<Defeito> findByDataResolucaoIsNullOrderByDataHoraAsc();

    // Problemas do posto e em quais motores
    List<Defeito> findByPassagem_Posto_IdOrderByDataHoraDesc(Integer idPosto);

    // Defeitos de um motor
    List<Defeito> findByPassagem_Motor_IdOrderByDataHoraAsc(Integer idMotor);

    // Defeitos registrados pelo operador
    List<Defeito> findByOperadorRegistro_IdOrderByDataHoraDesc(Integer idOperador);

    // Defeitos sanados pelo operador
    List<Defeito> findByOperadorResolucao_IdOrderByDataResolucaoDesc(Integer idOperador);

    // Defeitos de um turno de trabalho
    List<Defeito> findByPassagem_TurnoTrabalho_IdOrderByDataHoraAsc(Integer idTurnoTrabalho);

    // Contagens para os painéis
    long countByDataResolucaoIsNull();

    long countByDataResolucaoIsNullAndPassagem_Motor_Status(StatusMotor status);

    long countByPassagem_Motor_IdAndDataResolucaoIsNull(Integer idMotor);

    // Defeitos registrados / sanados a partir de um momento (ex.: início do turno)
    long countByDataHoraGreaterThanEqual(LocalDateTime inicio);

    long countByDataResolucaoGreaterThanEqual(LocalDateTime inicio);

    // Motores que saíram da linha a partir de um momento e tiveram algum defeito
    @Query("""
            select distinct d.passagem.motor.id from Defeito d
            where d.passagem.motor.dataSaida >= :inicio
            """)
    List<Integer> motoresComDefeitoFinalizadosDesde(@Param("inicio") LocalDateTime inicio);

    // Motores na linha com defeito em aberto
    @Query("""
            select count(distinct d.passagem.motor.id) from Defeito d
            where d.dataResolucao is null and d.passagem.motor.status = :status
            """)
    long contarMotoresComDefeitoAberto(@Param("status") StatusMotor status);

    // RN12 / RN33: defeito não sanado até a saída do motor (em aberto ou sanado depois da saída)
    @Query("""
            select count(d) > 0 from Defeito d
            where d.passagem.motor.id = :idMotor
              and (d.dataResolucao is null or d.dataResolucao > :saida)
            """)
    boolean existeDefeitoAbertoNaSaida(@Param("idMotor") Integer idMotor, @Param("saida") LocalDateTime saida);
}
