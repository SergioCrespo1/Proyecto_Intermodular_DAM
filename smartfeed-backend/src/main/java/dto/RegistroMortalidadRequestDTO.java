package dto;

import domain.model.RegistroMortalidad.CausaMortalidad;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RegistroMortalidadRequestDTO(
        @NotNull
        Integer idLotePeces,

        LocalDate fecha,

        @NotNull
        @Min(value = 1)
        Integer pecesMuertos,

        CausaMortalidad causaProbable,

        @NotNull
        Integer idUsuario
) {}

