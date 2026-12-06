package dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RegistroConsumoResponseDTO(
        Integer idRegistroConsumo,
        Integer idProgramacion,
        String estadoOrden,
        BigDecimal sacosTotalesGastados,
        BigDecimal kilosTotalesSuministrados,
        Byte respuestaAlimentaria,
        LocalDateTime fechaHoraSincronizacion
) {}
