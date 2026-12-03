package co.edu.uts.vestigia.subastas.modelo;

import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import java.util.Objects;

@Entity
@Table(name = "seguimiento", uniqueConstraints = {
        @UniqueConstraint(name = "uk_seguimiento_usuario_subasta", columnNames = {"usuario_id", "subasta_id"})
})
public class Seguimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_seguimiento_usuario"))
    private Usuario usuario;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subasta_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_seguimiento_subasta"))
    private Subasta subasta;

    @NotNull
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected Seguimiento() {
    }

    public Seguimiento(Usuario usuario, Subasta subasta) {
        this.usuario = Objects.requireNonNull(usuario);
        this.subasta = Objects.requireNonNull(subasta);
    }

    @PrePersist
    private void alCrear() {
        if (creadoEn == null) {
            creadoEn = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Subasta getSubasta() {
        return subasta;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
