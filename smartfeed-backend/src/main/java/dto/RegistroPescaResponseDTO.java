package dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RegistroPescaResponseDTO(
        Integer idPesca,
        Integer idLotePeces,
        String codigoLote,
        LocalDate fecha,
        Integer pecesCapturados,
        BigDecimal biomasaExtraidaKg,
        BigDecimal pesoMedioPescaG,
        String destinoComercial,
        String albaranPesca,
        Integer cantidadRestante,
        BigDecimal biomasaRestanteKg,
        String estadoLote,
        LocalDateTime fechaHoraRegistro
) {}

