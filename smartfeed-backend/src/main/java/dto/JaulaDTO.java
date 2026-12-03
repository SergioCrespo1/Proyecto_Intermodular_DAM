package dto;

import domain.model.Jaula.EstadoOperativo;

import java.math.BigDecimal;

public record JaulaDTO(
        Integer idJaula,
        String codigoJaula,
        BigDecimal diametroM,
        EstadoOperativo estadoOperativo
) {}
