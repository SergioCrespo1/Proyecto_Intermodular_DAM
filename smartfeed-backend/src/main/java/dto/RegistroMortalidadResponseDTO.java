package dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RegistroMortalidadResponseDTO(
        Integer idMortalidad,
        Integer idLotePeces,
        String codigoLote,
        LocalDate fecha,
        Integer pecesMuertos,
        String causaProbable,
        Integer cantidadRestante,
        BigDecimal biomasaRestanteKg,
        LocalDateTime fechaHoraRegistro
) {}

