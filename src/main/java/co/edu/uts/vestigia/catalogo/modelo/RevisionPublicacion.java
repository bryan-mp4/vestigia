package co.edu.uts.vestigia.catalogo.modelo;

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

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "revision_publicacion")
public class RevisionPublicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "objeto_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_revision_objeto"))
    private Objeto objeto;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "moderador_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_revision_moderador"))
    private Usuario moderador;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false, length = 30)
    private DecisionRevision decision;

    @Column(name = "comentario", columnDefinition = "TEXT")
    private String comentario;

    @NotNull
    @Column(name = "decidida_en", nullable = false, updatable = false)
    private Instant decididaEn;

    protected RevisionPublicacion() {
    }

    public RevisionPublicacion(Objeto objeto, Usuario moderador, DecisionRevision decision, String comentario) {
        this.objeto = Objects.requireNonNull(objeto);
        this.moderador = Objects.requireNonNull(moderador);
        this.decision = Objects.requireNonNull(decision);
        this.comentario = comentario;
    }

    @PrePersist
    private void alCrear() {
        if (decididaEn == null) {
            decididaEn = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Objeto getObjeto() {
        return objeto;
    }

    public Usuario getModerador() {
        return moderador;
    }

    public DecisionRevision getDecision() {
        return decision;
    }

    public String getComentario() {
        return comentario;
    }

    public Instant getDecididaEn() {
        return decididaEn;
    }
}
