package repository;

import domain.model.RegistroPesca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistroPescaRepository extends JpaRepository<RegistroPesca, Integer> {

    List<RegistroPesca> findByLotePecesIdLotePecesOrderByFechaDescIdPescaDesc(Integer idLotePeces);
}

