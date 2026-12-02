package domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "REGISTRO_PESCA",
        indexes = {
                @Index(name = "idx_pesca_lote_fecha", columnList = "id_lote_peces, fecha")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistroPesca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pesca")
    private Integer idPesca;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lote_peces", nullable = false)
    private LotePeces lotePeces;

    @NotNull
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @NotNull
    @Min(0)
    @Column(name = "peces_capturados", nullable = false)
    private Integer pecesCapturados;

    @NotNull
    @DecimalMin(value = "0.0")
    @Column(name = "biomasa_extraida_kg", nullable = false, precision = 9, scale = 2)
    private BigDecimal biomasaExtraidaKg;

    @NotNull
    @DecimalMin(value = "0.0")
    @Column(name = "peso_medio_pesca_g", nullable = false, precision = 6, scale = 2)
    private BigDecimal pesoMedioPescaG;

    @NotBlank
    @Size(max = 100)
    @Column(name = "destino_comercial", nullable = false, length = 100)
    private String destinoComercial;

    @Size(max = 50)
    @Column(name = "albaran_pesca", length = 50)
    private String albaranPesca;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @NotNull
    @Column(name = "fecha_hora_registro", nullable = false)
    private LocalDateTime fechaHoraRegistro;
}