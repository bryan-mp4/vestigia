package co.edu.uts.vestigia.subastas.modelo;

import co.edu.uts.vestigia.catalogo.modelo.Objeto;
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
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "subasta")
public class Subasta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "objeto_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_subasta_objeto"))
    private Objeto objeto;

    @Positive
    @Column(name = "precio_base_cop", nullable = false)
    private Long precioBaseCop;

    @Positive
    @Column(name = "incremento_minimo_cop", nullable = false)
    private Long incrementoMinimoCop;

    @Column(name = "precio_final_cop")
    private Long precioFinalCop;

    @NotNull
    @Column(name = "fecha_inicio", nullable = false)
    private Instant fechaInicio;

    @NotNull
    @Column(name = "fecha_fin", nullable = false)
    private Instant fechaFin;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoSubasta estado = EstadoSubasta.PROGRAMADA;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado", length = 20)
    private ResultadoSubasta resultado;

    @Column(name = "sin_verificacion", nullable = false)
    private boolean sinVerificacion = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ganador_id",
            foreignKey = @ForeignKey(name = "fk_subasta_ganador"))
    private Usuario ganador;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @NotNull
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected Subasta() {
    }

    public Subasta(Objeto objeto, Long precioBaseCop, Long incrementoMinimoCop,
                   Instant fechaInicio, Instant fechaFin, EstadoSubasta estado) {
        this.objeto = Objects.requireNonNull(objeto);
        this.precioBaseCop = Objects.requireNonNull(precioBaseCop);
        this.incrementoMinimoCop = Objects.requireNonNull(incrementoMinimoCop);
        this.fechaInicio = Objects.requireNonNull(fechaInicio);
        this.fechaFin = Objects.requireNonNull(fechaFin);
        this.estado = estado == null ? EstadoSubasta.PROGRAMADA : estado;
    }

    @PrePersist
    private void alCrear() {
        if (creadoEn == null) {
            creadoEn = Instant.now();
        }
        if (version == null) {
            version = 0L;
        }
    }

    public EstadoSubasta estadoEfectivo(Instant ahora) {
        if (estado == EstadoSubasta.FINALIZADA) {
            return EstadoSubasta.FINALIZADA;
        }
        if (estado == EstadoSubasta.PROGRAMADA) {
            if (!ahora.isBefore(fechaFin)) {
                return EstadoSubasta.FINALIZADA;
            }
            if (!ahora.isBefore(fechaInicio)) {
                return EstadoSubasta.ACTIVA;
            }
            return EstadoSubasta.PROGRAMADA;
        }
        if (estado == EstadoSubasta.ACTIVA) {
            if (!ahora.isBefore(fechaFin)) {
                return EstadoSubasta.FINALIZADA;
            }
            return EstadoSubasta.ACTIVA;
        }
        return estado;
    }

    public Long getId() {
        return id;
    }

    public Objeto getObjeto() {
        return objeto;
    }

    public Long getPrecioBaseCop() {
        return precioBaseCop;
    }

    public void setPrecioBaseCop(Long precioBaseCop) {
        this.precioBaseCop = precioBaseCop;
    }

    public Long getIncrementoMinimoCop() {
        return incrementoMinimoCop;
    }

    public void setIncrementoMinimoCop(Long incrementoMinimoCop) {
        this.incrementoMinimoCop = incrementoMinimoCop;
    }

    public Long getPrecioFinalCop() {
        return precioFinalCop;
    }

    public void setPrecioFinalCop(Long precioFinalCop) {
        this.precioFinalCop = precioFinalCop;
    }

    public Instant getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Instant fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Instant getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Instant fechaFin) {
        this.fechaFin = fechaFin;
    }

    public EstadoSubasta getEstado() {
        return estado;
    }

    public void setEstado(EstadoSubasta estado) {
        this.estado = estado;
    }

    public ResultadoSubasta getResultado() {
        return resultado;
    }

    public void setResultado(ResultadoSubasta resultado) {
        this.resultado = resultado;
    }

    public Usuario getGanador() {
        return ganador;
    }

    public void setGanador(Usuario ganador) {
        this.ganador = ganador;
    }

    public boolean isSinVerificacion() {
        return sinVerificacion;
    }

    public void setSinVerificacion(boolean sinVerificacion) {
        this.sinVerificacion = sinVerificacion;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
