package co.edu.uts.vestigia.disputas.modelo;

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
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "mensaje_disputa")
public class MensajeDisputa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disputa_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_mensaje_disputa_disputa"))
    private Disputa disputa;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_mensaje_disputa_autor"))
    private Usuario autor;

    @NotNull
    @Column(name = "contenido", nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @NotNull
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected MensajeDisputa() {
    }

    public MensajeDisputa(Disputa disputa, Usuario autor, String contenido) {
        this.disputa = Objects.requireNonNull(disputa);
        this.autor = Objects.requireNonNull(autor);
        this.contenido = Objects.requireNonNull(contenido).trim();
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

    public Disputa getDisputa() {
        return disputa;
    }

    public Usuario getAutor() {
        return autor;
    }

    public String getContenido() {
        return contenido;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
