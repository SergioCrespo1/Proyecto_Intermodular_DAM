
package dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RegistroTemperaturaDTO(
        Integer idTemperatura,
        LocalDate fecha,
        BigDecimal temperaturaC,
        LocalDateTime fechaHoraRegistro,
        Integer idUsuario,
        String nombreUsuario
) {}

