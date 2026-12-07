package service;

import domain.model.*;
import domain.model.LotePienso.EstadoLote;
import dto.LineaConsumoDTO;
import dto.RegistroConsumoResponseDTO;
import dto.SincronizacionConsumoDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.LotePecesRepository;
import repository.LotePiensoRepository;
import repository.ProgramacionTomaRepository;
import repository.RegistroConsumoRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConsumoService {

    private static final BigDecimal KG_POR_SACO = new BigDecimal("25.00");

    private final LotePiensoRepository lotePiensoRepository;
    private final RegistroConsumoRepository registroConsumoRepository;
    private final ProgramacionTomaRepository programacionTomaRepository;
    private final LotePecesRepository lotePecesRepository;

    @Transactional(readOnly = true)
    public List<LotePienso> obtenerLotesDisponiblesFEFO(Integer idPienso) {
        return lotePiensoRepository.findLotesDisponiblesFEFO(
                idPienso,
                EstadoLote.ACTIVO,
                BigDecimal.ZERO
        );
    }

    @Transactional
    public RegistroConsumoResponseDTO sincronizarConsumo(SincronizacionConsumoDTO dto) {

        Optional<RegistroConsumo> existente =
                registroConsumoRepository.findByIdProgramacion(dto.idProgramacion());

        if (existente.isPresent()) {
            return mapearAResponse(existente.get(), EstadoOrden.REALIZADA.name());
        }

        ProgramacionToma orden = programacionTomaRepository.findById(dto.idProgramacion())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe la orden con ID: " + dto.idProgramacion()
                ));

        RegistroConsumo registro = new RegistroConsumo();
        registro.setIdProgramacion(dto.idProgramacion());
        registro.setHoraInicio(dto.horaInicio());
        registro.setHoraFin(dto.horaFin());
        registro.setRespuestaAlimentaria(dto.respuestaAlimentaria());
        registro.setIdUsuario(dto.idUsuario());
        registro.setFechaHoraSincronizacion(LocalDateTime.now());

        BigDecimal sacosTotales = BigDecimal.ZERO;

        for (LineaConsumoDTO lineaDto : dto.lineas()) {

            LotePienso lotePienso = lotePiensoRepository.findById(lineaDto.idLotePienso())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "No existe el lote de pienso con ID: " + lineaDto.idLotePienso()
                    ));

            if (lotePienso.getSacosDisponibles().compareTo(lineaDto.sacosGastados()) < 0) {
                throw new IllegalStateException(
                        "Stock insuficiente en lote " + lotePienso.getCodigoLoteFabrica()
                                + ". Disponibles: " + lotePienso.getSacosDisponibles()
                                + ", solicitados: " + lineaDto.sacosGastados()
                );
            }

            BigDecimal nuevoStock = lotePienso.getSacosDisponibles()
                    .subtract(lineaDto.sacosGastados());

            lotePienso.setSacosDisponibles(nuevoStock);

            if (nuevoStock.compareTo(BigDecimal.ZERO) == 0) {
                lotePienso.setEstadoLote(EstadoLote.AGOTADO);
            }

            lotePiensoRepository.save(lotePienso);

            LineaConsumoPienso linea = new LineaConsumoPienso();
            linea.setLotePienso(lotePienso);
            linea.setSacosGastados(lineaDto.sacosGastados());

            registro.addLinea(linea);

            sacosTotales = sacosTotales.add(lineaDto.sacosGastados());
        }

        RegistroConsumo guardado = registroConsumoRepository.save(registro);

        orden.setEstadoOrden(EstadoOrden.REALIZADA);
        programacionTomaRepository.save(orden);

        actualizarBiomasaPorIngesta(orden.getLotePeces(), sacosTotales);

        return mapearAResponse(guardado, orden.getEstadoOrden().name());
    }

    private void actualizarBiomasaPorIngesta(
            LotePeces lotePeces,
            BigDecimal sacosTotales
    ) {
        if (lotePeces == null
                || lotePeces.getCantidadActual() == null
                || lotePeces.getCantidadActual() <= 0) {
            return;
        }

        BigDecimal fcr = (lotePeces.getEspecie() != null
                && lotePeces.getEspecie().getFcrReferenciaMedio() != null)
                ? lotePeces.getEspecie().getFcrReferenciaMedio()
                : new BigDecimal("1.60");

        BigDecimal kgPienso = sacosTotales.multiply(KG_POR_SACO);

        BigDecimal deltaBiomasaKg = kgPienso.divide(
                fcr,
                2,
                RoundingMode.HALF_UP
        );

        BigDecimal nuevaBiomasa = lotePeces.getBiomasaActualKg()
                .add(deltaBiomasaKg);

        lotePeces.setBiomasaActualKg(nuevaBiomasa);

        BigDecimal nuevoPesoMedioG = nuevaBiomasa
                .multiply(new BigDecimal("1000"))
                .divide(
                        BigDecimal.valueOf(lotePeces.getCantidadActual()),
                        2,
                        RoundingMode.HALF_UP
                );

        lotePeces.setPesoMedioActualG(nuevoPesoMedioG);

        lotePecesRepository.save(lotePeces);
    }

    private RegistroConsumoResponseDTO mapearAResponse(
            RegistroConsumo registro,
            String estadoOrden
    ) {
        BigDecimal sacos = registro.getDetalles().stream()
                .map(LineaConsumoPienso::getSacosGastados)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new RegistroConsumoResponseDTO(
                registro.getIdRegistroConsumo(),
                registro.getIdProgramacion(),
                estadoOrden,
                sacos,
                sacos.multiply(KG_POR_SACO),
                registro.getRespuestaAlimentaria(),
                registro.getFechaHoraSincronizacion()
        );
    }
}
