package domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "INCIDENCIA_MANTENIMIENTO",
        indexes = {
                @Index(name = "idx_incidencia_jaula_estado", columnList = "id_jaula, estado")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IncidenciaMantenimiento {

    public enum TipoIncidencia {
        ROTURA_RED, DESPERFECTO_FLOTADOR, CABO_FONDEO, DEPREDADOR, TEMPORAL, OTRO
    }

    public enum GravedadIncidencia {
        BAJA, MEDIA, URGENTE
    }

    public enum EstadoIncidencia {
        PENDIENTE, EN_REPARACION, RESUELTA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_incidencia")
    private Integer idIncidencia;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_jaula", nullable = false)
    private Jaula jaula;

    @NotNull
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_incidencia", nullable = false)
    private TipoIncidencia tipoIncidencia;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "gravedad", nullable = false)
    private GravedadIncidencia gravedad;

    @NotBlank
    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Size(max = 255)
    @Column(name = "foto_url", length = 255)
    private String fotoUrl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoIncidencia estado = EstadoIncidencia.PENDIENTE;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
}