package controller;

import domain.model.LotePeces;
import dto.JaulaDTO;
import dto.LotePecesDTO;

import org.springframework.transaction.annotation.Transactional;
import repository.JaulaRepository;
import repository.LotePecesRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*") // Permite la comunicación desde JavaFX y navegadores
public class InstalacionesController {

    private final JaulaRepository jaulaRepository;
    private final LotePecesRepository lotePecesRepository;

    public InstalacionesController(JaulaRepository jaulaRepository, LotePecesRepository lotePecesRepository) {
        this.jaulaRepository = jaulaRepository;
        this.lotePecesRepository = lotePecesRepository;
    }

    /**
     * Endpoint para que el cliente de escritorio cargue el selector o mapa de jaulas
     * GET /api/v1/jaulas
     */
    @GetMapping("/jaulas")
    public ResponseEntity<List<JaulaDTO>> obtenerJaulas() {
        List<JaulaDTO> jaulas = jaulaRepository.findAll()
                .stream()
                .map(jaula -> new JaulaDTO(
                        jaula.getIdJaula(),
                        jaula.getCodigoJaula(),
                        jaula.getDiametroM(),
                        jaula.getEstadoOperativo()
                ))
                .toList();
        return ResponseEntity.ok(jaulas);
    }

    /**
     * Endpoint para consultar los lotes de peces registrados
     * GET /api/v1/lotes-peces
     */
    @GetMapping("/lotes-peces")
    @Transactional(readOnly = true)
    public ResponseEntity<List<LotePecesDTO>> obtenerLotesPeces() {
        List<LotePecesDTO> lotes = lotePecesRepository.findAllConRelaciones()
                .stream()
                .map(lote -> new LotePecesDTO(
                        lote.getIdLotePeces(),
                        lote.getCodigoLote(),
                        lote.getEspecie() != null ? lote.getEspecie().getNombreComun() : "Sin especie",
                        lote.getJaulaActual() != null ? lote.getJaulaActual().getCodigoJaula() : "Sin jaula",
                        lote.getCantidadActual(),
                        lote.getPesoMedioActualG(),
                        lote.getBiomasaActualKg(),
                        lote.getEstadoLote(),
                        lote.getFechaSiembra()
                ))
                .toList();
        return ResponseEntity.ok(lotes);
    }

    /**
     * Endpoint para el TableView principal de la oficina (solo lotes activos en engorde)
     * GET /api/v1/lotes-peces/activos
     */
    @GetMapping("/lotes-peces/activos")
    @Transactional(readOnly = true)
    public ResponseEntity<List<LotePecesDTO>> obtenerLotesActivos() {
        List<LotePecesDTO> lotes = lotePecesRepository.findByEstadoLoteConRelaciones(LotePeces.EstadoLote.EN_ENGORDE)
                .stream()
                .map(lote -> new LotePecesDTO(
                        lote.getIdLotePeces(),
                        lote.getCodigoLote(),
                        lote.getEspecie() != null ? lote.getEspecie().getNombreComun() : "Sin especie",
                        lote.getJaulaActual() != null ? lote.getJaulaActual().getCodigoJaula() : "Sin jaula",
                        lote.getCantidadActual(),
                        lote.getPesoMedioActualG(),
                        lote.getBiomasaActualKg(),
                        lote.getEstadoLote(),
                        lote.getFechaSiembra()
                ))
                .toList();
        return ResponseEntity.ok(lotes);
    }
}
