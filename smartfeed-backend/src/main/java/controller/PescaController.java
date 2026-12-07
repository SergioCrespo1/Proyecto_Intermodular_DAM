package controller;

import dto.RegistroPescaRequestDTO;
import dto.RegistroPescaResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.PescaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pescas")
@CrossOrigin(origins = "*")
public class PescaController {

    private final PescaService pescaService;

    public PescaController(PescaService pescaService) {
        this.pescaService = pescaService;
    }

    @PostMapping
    public ResponseEntity<RegistroPescaResponseDTO> registrarPesca(
            @Valid @RequestBody RegistroPescaRequestDTO request) {
        RegistroPescaResponseDTO response = pescaService.registrarPesca(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/lote/{idLotePeces}")
    public ResponseEntity<List<RegistroPescaResponseDTO>> listarPorLote(
            @PathVariable Integer idLotePeces) {
        return ResponseEntity.ok(pescaService.listarPorLote(idLotePeces));
    }
}

