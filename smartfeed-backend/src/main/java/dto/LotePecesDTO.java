package dto;

import domain.model.LotePeces.EstadoLote;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LotePecesDTO(
        Integer idLotePeces,
        String codigoLote,
        String nombreEspecie,
        String codigoJaula,
        Integer cantidadActual,
        BigDecimal pesoMedioActualG,
        BigDecimal biomasaActualKg,
        EstadoLote estadoLote,
        LocalDate fechaSiembra
) {}