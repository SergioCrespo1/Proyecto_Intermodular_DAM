package dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistroPescaRequestDTO(
        @NotNull
        Integer idLotePeces,

        LocalDate fecha,

        @NotNull
        @Min(value = 1)
        Integer pecesCapturados,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal biomasaExtraidaKg,

        @NotBlank
        @Size(max = 100)
        String destinoComercial,

        @Size(max = 50)
        String albaranPesca,

        @NotNull
        Integer idUsuario
) {}

