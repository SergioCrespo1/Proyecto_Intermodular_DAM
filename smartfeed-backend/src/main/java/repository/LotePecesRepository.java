
package repository;

import domain.model.LotePeces;
import domain.model.LotePeces.EstadoLote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LotePecesRepository extends JpaRepository<LotePeces, Integer> {

    Optional<LotePeces> findByCodigoLote(String codigoLote);

    List<LotePeces> findByEstadoLote(EstadoLote estadoLote);

    /**
     * Carga todos los lotes trayendo en la misma consulta SQL la especie y la jaula actual,
     * evitando el error LazyInitializationException y eliminando el problema N+1.
     */
    @Query("SELECT l FROM LotePeces l LEFT JOIN FETCH l.especie LEFT JOIN FETCH l.jaulaActual")
    List<LotePeces> findAllConRelaciones();

    /**
     * Carga los lotes filtrados por estado (ej. EN_ENGORDE) con sus relaciones cargadas.
     */
    @Query("SELECT l FROM LotePeces l LEFT JOIN FETCH l.especie LEFT JOIN FETCH l.jaulaActual WHERE l.estadoLote = :estadoLote")
    List<LotePeces> findByEstadoLoteConRelaciones(@Param("estadoLote") EstadoLote estadoLote);
}

