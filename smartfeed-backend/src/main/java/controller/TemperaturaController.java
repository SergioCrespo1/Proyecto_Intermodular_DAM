package controller;

import domain.model.RegistroTemperatura;
import domain.model.Usuario;
import dto.CrearTemperaturaRequest;
import dto.RegistroTemperaturaDTO;
import repository.RegistroTemperaturaRepository;
import repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/temperaturas")
@CrossOrigin(origins = "*")
public class TemperaturaController {

    private final RegistroTemperaturaRepository temperaturaRepository;
    private final UsuarioRepository usuarioRepository;

    public TemperaturaController(RegistroTemperaturaRepository temperaturaRepository,
                                 UsuarioRepository usuarioRepository) {
        this.temperaturaRepository = temperaturaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Devuelve la lectura de hoy si ya ha sido registrada
     * GET /api/v1/temperaturas/hoy
     */
    @GetMapping("/hoy")
    @Transactional(readOnly = true)
    public ResponseEntity<RegistroTemperaturaDTO> obtenerTemperaturaHoy() {
        return temperaturaRepository.findByFecha(LocalDate.now())
                .map(t -> ResponseEntity.ok(mapearADTO(t)))
                .orElse(ResponseEntity.noContent().build()); // 204 No Content si hoy aún no se midió
    }

    /**
     * Devuelve la última temperatura histórica registrada en la granja
     * GET /api/v1/temperaturas/ultima
     */
    @GetMapping("/ultima")
    @Transactional(readOnly = true)
    public ResponseEntity<RegistroTemperaturaDTO> obtenerUltimaTemperatura() {
        return temperaturaRepository.findUltimaTemperatura()
                .map(t -> ResponseEntity.ok(mapearADTO(t)))
                .orElse(ResponseEntity.noContent().build());
    }

    /**
     * Registra o actualiza la temperatura matinal
     * POST /api/v1/temperaturas
     */
    @PostMapping
    @Transactional
    public ResponseEntity<RegistroTemperaturaDTO> registrarTemperatura(@Valid @RequestBody CrearTemperaturaRequest request) {
        LocalDate fecha = (request.fecha() != null) ? request.fecha() : LocalDate.now();

        // Buscar si ya existe para esa fecha (garantiza idempotencia con el UNIQUE de BD)
        RegistroTemperatura registro = temperaturaRepository.findByFecha(fecha)
                .orElseGet(() -> {
                    RegistroTemperatura nuevo = new RegistroTemperatura();
                    nuevo.setFecha(fecha);
                    return nuevo;
                });

        registro.setTemperaturaC(request.temperaturaC());
        registro.setFechaHoraRegistro(LocalDateTime.now());

        // Asignar usuario si se proporciona
        if (request.idUsuario() != null && usuarioRepository != null) {
            Usuario u = usuarioRepository.findById(request.idUsuario()).orElse(null);
            registro.setUsuario(u);
        }

        RegistroTemperatura guardado = temperaturaRepository.save(registro);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapearADTO(guardado));
    }

    private RegistroTemperaturaDTO mapearADTO(RegistroTemperatura t) {
        Integer idUsuario = (t.getUsuario() != null) ? t.getUsuario().getIdUsuario() : null;
        String nombreUsuario = (t.getUsuario() != null) ? t.getUsuario().getNombreCompleto() : "Desconocido";

        return new RegistroTemperaturaDTO(
                t.getIdTemperatura(),
                t.getFecha(),
                t.getTemperaturaC(),
                t.getFechaHoraRegistro(),
                idUsuario,
                nombreUsuario
        );
    }
}
