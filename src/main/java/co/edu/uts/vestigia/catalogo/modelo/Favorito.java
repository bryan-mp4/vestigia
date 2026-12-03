package co.edu.uts.vestigia.catalogo.modelo;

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
@Table(name = "favorito", uniqueConstraints = {
        @UniqueConstraint(name = "uk_favorito_usuario_objeto", columnNames = {"usuario_id", "objeto_id"})
})
public class Favorito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_favorito_usuario"))
    private Usuario usuario;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "objeto_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_favorito_objeto"))
    private Objeto objeto;

    @NotNull
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected Favorito() {
    }

    public Favorito(Usuario usuario, Objeto objeto) {
        this.usuario = Objects.requireNonNull(usuario);
        this.objeto = Objects.requireNonNull(objeto);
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

    public Objeto getObjeto() {
        return objeto;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
