package dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class CalculoRacionDTO {

    private Integer idLotePeces;
    private String codigoLote;
    private LocalDate fechaCalculo;

    private BigDecimal biomasaCalculoKg;
    private BigDecimal pesoMedioCalculoG;
    private BigDecimal temperaturaCalculoC;
    private BigDecimal tasaSfrPorc;

    private BigDecimal racionTeoricaKg;
    private BigDecimal sacosProgramados;

    private Integer totalTomasDia;
    private BigDecimal sacosPorToma;
}
