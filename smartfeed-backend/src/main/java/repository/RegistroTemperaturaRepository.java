package repository;

import domain.model.RegistroTemperatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface RegistroTemperaturaRepository extends JpaRepository<RegistroTemperatura, Integer> {

    // Buscar por la fecha exacta (garantizado único por la restricción de BD)
    Optional<RegistroTemperatura> findByFecha(LocalDate fecha);

    // Obtener la última temperatura registrada en la granja
    @Query("SELECT r FROM RegistroTemperatura r ORDER BY r.fecha DESC, r.fechaHoraRegistro DESC LIMIT 1")
    Optional<RegistroTemperatura> findUltimaTemperatura();
}