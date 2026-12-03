package co.edu.uts.vestigia.catalogo.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "categoria", uniqueConstraints = {
        @UniqueConstraint(name = "uk_categoria_nombre", columnNames = "nombre")
})
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "activa", nullable = false)
    private boolean activa = true;

    @NotNull
    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    protected Categoria() {
    }

    public Categoria(String nombre) {
        this.nombre = Objects.requireNonNull(nombre).trim();
        this.activa = true;
    }

    @PrePersist
    private void alCrear() {
        if (creadaEn == null) {
            creadaEn = Instant.now();
        }
    }

    public void desactivar() {
        activa = false;
    }

    public void activar() {
        activa = true;
    }

    public void cambiarNombre(String nombre) {
        this.nombre = Objects.requireNonNull(nombre).trim();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActiva() {
        return activa;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }
}
