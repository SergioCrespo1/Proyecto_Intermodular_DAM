package repository;

import domain.model.Jaula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JaulaRepository extends JpaRepository<Jaula, Integer> {

    Optional<Jaula> findByCodigoJaula(String codigoJaula);

}