package dev.felippevaz.vdf_api.repositories;

import dev.felippevaz.vdf_api.models.Motor;
import dev.felippevaz.vdf_api.models.StatusMotor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MotorRepository extends JpaRepository<Motor, Integer> {

    // Motores por status
    List<Motor> findByStatus(StatusMotor status);

    // Motores que saíram da linha a partir de um momento (ex.: início do turno)
    List<Motor> findByDataSaidaGreaterThanEqual(LocalDateTime inicio);

    // Motores que entraram na linha a partir de um momento
    long countByDataEntradaGreaterThanEqual(LocalDateTime inicio);
}
