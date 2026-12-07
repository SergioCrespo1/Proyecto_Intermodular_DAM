package service;

import domain.model.LotePeces;
import domain.model.RegistroMortalidad;
import domain.model.RegistroMortalidad.CausaMortalidad;
import domain.model.Usuario;
import dto.RegistroMortalidadRequestDTO;
import dto.RegistroMortalidadResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import repository.LotePecesRepository;
import repository.RegistroMortalidadRepository;
import repository.UsuarioRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MortalidadService {

    private static final BigDecimal GRAMOS_POR_KG = new BigDecimal("1000");

    private final RegistroMortalidadRepository mortalidadRepository;
    private final LotePecesRepository lotePecesRepository;
    private final UsuarioRepository usuarioRepository;

    public MortalidadService(RegistroMortalidadRepository mortalidadRepository,
                             LotePecesRepository lotePecesRepository,
                             UsuarioRepository usuarioRepository) {
        this.mortalidadRepository = mortalidadRepository;
        this.lotePecesRepository = lotePecesRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public RegistroMortalidadResponseDTO registrarBajas(RegistroMortalidadRequestDTO request) {
        LotePeces lote = lotePecesRepository.findById(request.idLotePeces())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lote de peces no encontrado: " + request.idLotePeces()));

        Usuario usuario = usuarioRepository.findById(request.idUsuario())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado: " + request.idUsuario()));

        if (request.pecesMuertos() > lote.getCantidadActual()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se pueden registrar " + request.pecesMuertos()
                            + " bajas: el lote solo tiene " + lote.getCantidadActual() + " peces vivos.");
        }

        int nuevaCantidad = lote.getCantidadActual() - request.pecesMuertos();
        BigDecimal nuevaBiomasaKg = BigDecimal.valueOf(nuevaCantidad)
                .multiply(lote.getPesoMedioActualG())
                .divide(GRAMOS_POR_KG, 2, RoundingMode.HALF_UP);

        lote.setCantidadActual(nuevaCantidad);
        lote.setBiomasaActualKg(nuevaBiomasaKg);
        lotePecesRepository.save(lote);

        RegistroMortalidad registro = new RegistroMortalidad();
        registro.setLotePeces(lote);
        registro.setFecha(request.fecha() != null ? request.fecha() : LocalDate.now());
        registro.setPecesMuertos(request.pecesMuertos());
        registro.setCausaProbable(
                request.causaProbable() != null ? request.causaProbable() : CausaMortalidad.NATURAL_DESCARTE);
        registro.setUsuario(usuario);
        registro.setFechaHoraRegistro(LocalDateTime.now());

        RegistroMortalidad guardado = mortalidadRepository.save(registro);

        return toResponseDTO(guardado, lote);
    }

    @Transactional(readOnly = true)
    public List<RegistroMortalidadResponseDTO> listarPorLote(Integer idLotePeces) {
        return mortalidadRepository
                .findByLotePecesIdLotePecesOrderByFechaDescIdMortalidadDesc(idLotePeces)
                .stream()
                .map(r -> toResponseDTO(r, r.getLotePeces()))
                .toList();
    }

    private RegistroMortalidadResponseDTO toResponseDTO(RegistroMortalidad r, LotePeces lote) {
        return new RegistroMortalidadResponseDTO(
                r.getIdMortalidad(),
                lote.getIdLotePeces(),
                lote.getCodigoLote(),
                r.getFecha(),
                r.getPecesMuertos(),
                r.getCausaProbable().name(),
                lote.getCantidadActual(),
                lote.getBiomasaActualKg(),
                r.getFechaHoraRegistro()
        );
    }
}

