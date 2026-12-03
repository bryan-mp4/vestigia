package co.edu.uts.vestigia.verificacion.modelo;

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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "dictamen")
public class Dictamen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "objeto_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_dictamen_objeto"))
    private Objeto objeto;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tasador_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_dictamen_tasador"))
    private Usuario tasador;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "resultado", nullable = false, length = 20)
    private ResultadoDictamen resultado;

    @NotNull
    @Size(min = 30)
    @Column(name = "justificacion", nullable = false, columnDefinition = "TEXT")
    private String justificacion;

    @Column(name = "valoracion_estimada_cop")
    private Long valoracionEstimadaCop;

    @NotNull
    @Column(name = "emitido_en", nullable = false, updatable = false)
    private Instant emitidoEn;

    protected Dictamen() {
    }

    public Dictamen(Objeto objeto, Usuario tasador, ResultadoDictamen resultado, String justificacion, Long valoracionEstimadaCop) {
        this.objeto = Objects.requireNonNull(objeto);
        this.tasador = Objects.requireNonNull(tasador);
        this.resultado = Objects.requireNonNull(resultado);
        this.justificacion = Objects.requireNonNull(justificacion).trim();
        this.valoracionEstimadaCop = valoracionEstimadaCop;
    }

    @PrePersist
    private void alCrear() {
        if (emitidoEn == null) {
            emitidoEn = Instant.now();
        }
    }

    public boolean esFavorable() {
        return resultado == ResultadoDictamen.AUTENTICO;
    }

    public Long getId() {
        return id;
    }

    public Objeto getObjeto() {
        return objeto;
    }

    public Usuario getTasador() {
        return tasador;
    }

    public ResultadoDictamen getResultado() {
        return resultado;
    }

    public String getJustificacion() {
        return justificacion;
    }

    public Long getValoracionEstimadaCop() {
        return valoracionEstimadaCop;
    }

    public Instant getEmitidoEn() {
        return emitidoEn;
    }
}
