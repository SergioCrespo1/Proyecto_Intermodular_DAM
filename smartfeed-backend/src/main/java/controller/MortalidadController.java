package controller;

import dto.RegistroMortalidadRequestDTO;
import dto.RegistroMortalidadResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.MortalidadService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mortalidad")
@CrossOrigin(origins = "*")
public class MortalidadController {

    private final MortalidadService mortalidadService;

    public MortalidadController(MortalidadService mortalidadService) {
        this.mortalidadService = mortalidadService;
    }

    @PostMapping
    public ResponseEntity<RegistroMortalidadResponseDTO> registrarBajas(
            @Valid @RequestBody RegistroMortalidadRequestDTO request) {
        RegistroMortalidadResponseDTO response = mortalidadService.registrarBajas(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/lote/{idLotePeces}")
    public ResponseEntity<List<RegistroMortalidadResponseDTO>> listarPorLote(
            @PathVariable Integer idLotePeces) {
        return ResponseEntity.ok(mortalidadService.listarPorLote(idLotePeces));
    }
}

