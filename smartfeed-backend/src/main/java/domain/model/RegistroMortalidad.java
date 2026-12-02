package domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "REGISTRO_MORTALIDAD",
        indexes = {
                @Index(name = "idx_mortalidad_lote_fecha", columnList = "id_lote_peces, fecha")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistroMortalidad {

    public enum CausaMortalidad {
        NATURAL_DESCARTE, ESTRES, PATOLOGIA, DESCONOCIDA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mortalidad")
    private Integer idMortalidad;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lote_peces", nullable = false)
    private LotePeces lotePeces;

    @NotNull
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @NotNull
    @Min(1)
    @Column(name = "peces_muertos", nullable = false)
    private Integer pecesMuertos;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "causa_probable", nullable = false)
    private CausaMortalidad causaProbable = CausaMortalidad.NATURAL_DESCARTE;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @NotNull
    @Column(name = "fecha_hora_registro", nullable = false)
    private LocalDateTime fechaHoraRegistro;
}