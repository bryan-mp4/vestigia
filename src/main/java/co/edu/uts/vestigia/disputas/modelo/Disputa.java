package co.edu.uts.vestigia.disputas.modelo;

import co.edu.uts.vestigia.subastas.modelo.Subasta;
import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(name = "disputa", uniqueConstraints = {
        @UniqueConstraint(name = "uk_disputa_subasta", columnNames = "subasta_id")
})
public class Disputa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subasta_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_disputa_subasta"))
    private Subasta subasta;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "iniciada_por_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_disputa_iniciada_por"))
    private Usuario iniciadaPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "moderador_id",
            foreignKey = @ForeignKey(name = "fk_disputa_moderador"))
    private Usuario moderador;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "motivo", nullable = false, length = 30)
    private MotivoDisputa motivo;

    @NotNull
    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoDisputa estado = EstadoDisputa.ABIERTA;

    @Enumerated(EnumType.STRING)
    @Column(name = "resolucion", length = 30)
    private ResolucionDisputa resolucion;

    @Column(name = "justificacion_resolucion", columnDefinition = "TEXT")
    private String justificacionResolucion;

    @NotNull
    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    @Column(name = "asignada_en")
    private Instant asignadaEn;

    @Column(name = "resuelta_en")
    private Instant resueltaEn;

    protected Disputa() {
    }

    public Disputa(Subasta subasta, Usuario iniciadaPor, MotivoDisputa motivo, String descripcion) {
        this.subasta = Objects.requireNonNull(subasta);
        this.iniciadaPor = Objects.requireNonNull(iniciadaPor);
        this.motivo = Objects.requireNonNull(motivo);
        this.descripcion = Objects.requireNonNull(descripcion).trim();
        this.estado = EstadoDisputa.ABIERTA;
    }

    @PrePersist
    private void alCrear() {
        if (creadaEn == null) {
            creadaEn = Instant.now();
        }
    }

    public boolean estaResuelta() {
        return estado == EstadoDisputa.RESUELTA;
    }

    public boolean involucraA(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        if (iniciadaPor.getId().equals(usuario.getId())) {
            return true;
        }
        if (subasta.getGanador() != null && subasta.getGanador().getId().equals(usuario.getId())) {
            return true;
        }
        return subasta.getObjeto().getVendedor().getId().equals(usuario.getId());
    }

    public boolean esModeradorAsignado(Usuario usuario) {
        return usuario != null && moderador != null && moderador.getId().equals(usuario.getId());
    }

    public void tomar(Usuario moderador) {
        if (estado != EstadoDisputa.ABIERTA) {
            throw new IllegalStateException("Solo se pueden tomar disputas abiertas.");
        }
        this.moderador = Objects.requireNonNull(moderador);
        this.estado = EstadoDisputa.EN_REVISION;
        this.asignadaEn = Instant.now();
    }

    public void resolver(ResolucionDisputa resolucion, String justificacion) {
        if (estado != EstadoDisputa.EN_REVISION) {
            throw new IllegalStateException("Solo se pueden resolver disputas en revisión.");
        }
        if (justificacion == null || justificacion.trim().length() < 30) {
            throw new IllegalArgumentException("La justificación debe tener al menos 30 caracteres.");
        }
        this.resolucion = Objects.requireNonNull(resolucion);
        this.justificacionResolucion = justificacion.trim();
        this.estado = EstadoDisputa.RESUELTA;
        this.resueltaEn = Instant.now();
    }

    public boolean dentroDePlazo(Instant ahora) {
        Instant limite = subasta.getFechaFin().plus(7, ChronoUnit.DAYS);
        return !ahora.isAfter(limite);
    }

    public Long getId() {
        return id;
    }

    public Subasta getSubasta() {
        return subasta;
    }

    public Usuario getIniciadaPor() {
        return iniciadaPor;
    }

    public Usuario getModerador() {
        return moderador;
    }

    public MotivoDisputa getMotivo() {
        return motivo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public EstadoDisputa getEstado() {
        return estado;
    }

    public ResolucionDisputa getResolucion() {
        return resolucion;
    }

    public String getJustificacionResolucion() {
        return justificacionResolucion;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }

    public Instant getAsignadaEn() {
        return asignadaEn;
    }

    public Instant getResueltaEn() {
        return resueltaEn;
    }
}
