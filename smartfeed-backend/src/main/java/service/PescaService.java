package service;

import domain.model.Jaula;
import domain.model.Jaula.EstadoOperativo;
import domain.model.LotePeces;
import domain.model.LotePeces.EstadoLote;
import domain.model.RegistroPesca;
import domain.model.Usuario;
import dto.RegistroPescaRequestDTO;
import dto.RegistroPescaResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import repository.JaulaRepository;
import repository.LotePecesRepository;
import repository.RegistroPescaRepository;
import repository.UsuarioRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PescaService {

    private static final BigDecimal GRAMOS_POR_KG = new BigDecimal("1000");

    private final RegistroPescaRepository pescaRepository;
    private final LotePecesRepository lotePecesRepository;
    private final JaulaRepository jaulaRepository;
    private final UsuarioRepository usuarioRepository;

    public PescaService(RegistroPescaRepository pescaRepository,
                        LotePecesRepository lotePecesRepository,
                        JaulaRepository jaulaRepository,
                        UsuarioRepository usuarioRepository) {
        this.pescaRepository = pescaRepository;
        this.lotePecesRepository = lotePecesRepository;
        this.jaulaRepository = jaulaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public RegistroPescaResponseDTO registrarPesca(RegistroPescaRequestDTO request) {
        LotePeces lote = lotePecesRepository.findById(request.idLotePeces())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lote de peces no encontrado: " + request.idLotePeces()));

        Usuario usuario = usuarioRepository.findById(request.idUsuario())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado: " + request.idUsuario()));

        if (request.pecesCapturados() > lote.getCantidadActual()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se pueden pescar " + request.pecesCapturados()
                            + " peces: el lote solo tiene " + lote.getCantidadActual() + " peces vivos.");
        }

        if (request.biomasaExtraidaKg().compareTo(lote.getBiomasaActualKg()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La biomasa extraída (" + request.biomasaExtraidaKg()
                            + " kg) supera la biomasa actual del lote (" + lote.getBiomasaActualKg() + " kg).");
        }

        BigDecimal pesoMedioPescaG = request.biomasaExtraidaKg()
                .multiply(GRAMOS_POR_KG)
                .divide(BigDecimal.valueOf(request.pecesCapturados()), 2, RoundingMode.HALF_UP);

        int nuevaCantidad = lote.getCantidadActual() - request.pecesCapturados();
        BigDecimal nuevaBiomasa = lote.getBiomasaActualKg().subtract(request.biomasaExtraidaKg());

        lote.setCantidadActual(nuevaCantidad);
        if (nuevaCantidad == 0) {
            lote.setBiomasaActualKg(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            lote.setEstadoLote(EstadoLote.COSECHADO);

            Jaula jaula = lote.getJaulaActual();
            if (jaula != null) {
                jaula.setEstadoOperativo(EstadoOperativo.VACIA);
                jaulaRepository.save(jaula);
            }
        } else {
            lote.setBiomasaActualKg(nuevaBiomasa);
            BigDecimal nuevoPesoMedio = nuevaBiomasa
                    .multiply(GRAMOS_POR_KG)
                    .divide(BigDecimal.valueOf(nuevaCantidad), 2, RoundingMode.HALF_UP);
            lote.setPesoMedioActualG(nuevoPesoMedio);
        }

        lotePecesRepository.save(lote);

        RegistroPesca pesca = new RegistroPesca();
        pesca.setLotePeces(lote);
        pesca.setFecha(request.fecha() != null ? request.fecha() : LocalDate.now());
        pesca.setPecesCapturados(request.pecesCapturados());
        pesca.setBiomasaExtraidaKg(request.biomasaExtraidaKg());
        pesca.setPesoMedioPescaG(pesoMedioPescaG);
        pesca.setDestinoComercial(request.destinoComercial());
        pesca.setAlbaranPesca(request.albaranPesca());
        pesca.setUsuario(usuario);
        pesca.setFechaHoraRegistro(LocalDateTime.now());

        RegistroPesca guardada = pescaRepository.save(pesca);
        return toResponseDTO(guardada, lote);
    }

    @Transactional(readOnly = true)
    public List<RegistroPescaResponseDTO> listarPorLote(Integer idLotePeces) {
        return pescaRepository
                .findByLotePecesIdLotePecesOrderByFechaDescIdPescaDesc(idLotePeces)
                .stream()
                .map(p -> toResponseDTO(p, p.getLotePeces()))
                .toList();
    }

    private RegistroPescaResponseDTO toResponseDTO(RegistroPesca p, LotePeces lote) {
        return new RegistroPescaResponseDTO(
                p.getIdPesca(),
                lote.getIdLotePeces(),
                lote.getCodigoLote(),
                p.getFecha(),
                p.getPecesCapturados(),
                p.getBiomasaExtraidaKg(),
                p.getPesoMedioPescaG(),
                p.getDestinoComercial(),
                p.getAlbaranPesca(),
                lote.getCantidadActual(),
                lote.getBiomasaActualKg(),
                lote.getEstadoLote().name(),
                p.getFechaHoraRegistro()
        );
    }
}
