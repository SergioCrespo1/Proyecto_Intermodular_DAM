package dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculoAlimentacionRequest {

    @NotNull
    private Integer idLotePeces;

    @NotNull
    @DecimalMin(value = "5.00")
    @DecimalMax(value = "32.00")
    private BigDecimal temperaturaAguaC;

    /**
     * Fecha para la que se planifica la faena (opcional, por defecto el día de hoy).
     */
    private LocalDate fechaProgramada;
}
