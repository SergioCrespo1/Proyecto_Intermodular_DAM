package controller;

import dto.CalculoAlimentacionRequest;
import dto.CalculoRacionDTO;
import domain.model.EstadoOrden;
import domain.model.LotePeces;
import domain.model.ProgramacionToma;
import domain.model.RegistroTemperatura;
import repository.ProgramacionTomaRepository;
import service.CalculoAlimentacionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/alimentacion")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permite llamadas desde JavaFX o app móvil en desarrollo

public class AlimentacionController {
    private final CalculoAlimentacionService calculoAlimentacionService;
    private final ProgramacionTomaRepository programacionTomaRepository;
    private final EntityManager entityManager; // Para obtener la referencia del lote sin acoplar repositorios ajenos

    /**
     * Simulación zootécnica: calcula raciones y sacos sin persistir en base de datos.
     * POST /api/v1/alimentacion/calcular
     */
    @PostMapping("/calcular")
    public ResponseEntity<CalculoRacionDTO> calcularRacion(@Valid @RequestBody CalculoAlimentacionRequest request) {
        LotePeces lote = entityManager.find(LotePeces.class, request.getIdLotePeces());
        if (lote == null) {
            throw new EntityNotFoundException("No se encontró el lote de peces con ID: " + request.getIdLotePeces());
        }

        RegistroTemperatura regTemp = new RegistroTemperatura();
        regTemp.setTemperaturaC(request.getTemperaturaAguaC());

        CalculoRacionDTO resultado = calculoAlimentacionService.calcularRacionDiaria(lote, regTemp);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Emisión formal: calcula y guarda las órdenes del día en PROGRAMACION_TOMA.
     * POST /api/v1/alimentacion/generar-ordenes
     */
    @PostMapping("/generar-ordenes")
    public ResponseEntity<List<ProgramacionToma>> generarOrdenes(@Valid @RequestBody CalculoAlimentacionRequest request) {
        LotePeces lote = entityManager.find(LotePeces.class, request.getIdLotePeces());
        if (lote == null) {
            throw new EntityNotFoundException("No se encontró el lote de peces con ID: " + request.getIdLotePeces());
        }
        RegistroTemperatura regTemp = new RegistroTemperatura();
        regTemp.setTemperaturaC(request.getTemperaturaAguaC());

        LocalDate fecha = (request.getFechaProgramada() != null) ? request.getFechaProgramada() : LocalDate.now();

        List<ProgramacionToma> ordenes = calculoAlimentacionService.generarOrdenesDiarias(lote, regTemp, fecha);
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenes);
    }

    /**
     * Consulta de faenas pendientes para la app móvil.
     * GET /api/v1/aliemntacion/ordenes/pendientes?fecha=2026-11-29
     */
    @GetMapping("/ordenes/pendientes")
    public ResponseEntity<List<ProgramacionToma>> obtenerOrdenesPendientes(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
                LocalDate fechaConsulta = (fecha != null) ? fecha : LocalDate.now();
                List<ProgramacionToma> pendientes = programacionTomaRepository
                        .findByFechaProgramadaAndEstadoOrden(fechaConsulta, EstadoOrden.PENDIENTE);

                return ResponseEntity.ok(pendientes);
    }
}

