package dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record SincronizacionConsumoDTO(
        @NotNull
        Integer idProgramacion,

        @NotNull
        LocalDateTime horaInicio,

        @NotNull
        LocalDateTime horaFin,

        @NotNull
        @Min(1)
        @Max(4)
        Byte respuestaAlimentaria,

        @NotNull
        Integer idUsuario,

        @NotEmpty
        @Valid
        List<LineaConsumoDTO> lineas
) {}
