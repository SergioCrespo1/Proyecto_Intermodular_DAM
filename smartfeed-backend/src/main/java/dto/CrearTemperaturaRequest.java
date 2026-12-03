
package dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearTemperaturaRequest(
        LocalDate fecha, // Si viene nula, el backend asumirá LocalDate.now()

        @NotNull(message = "La temperatura es obligatoria")
        @DecimalMin(value = "0.00", message = "La temperatura no puede ser inferior a 0.0 °C")
        @DecimalMax(value = "40.00", message = "La temperatura no puede superar los 40.0 °C")
        BigDecimal temperaturaC,

        Integer idUsuario // ID del operario/buzo que reporta
) {}

