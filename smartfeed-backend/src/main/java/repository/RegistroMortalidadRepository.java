package repository;

import domain.model.RegistroMortalidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistroMortalidadRepository extends JpaRepository<RegistroMortalidad, Integer> {

    List<RegistroMortalidad> findByLotePecesIdLotePecesOrderByFechaDescIdMortalidadDesc(Integer idLotePeces);
}

