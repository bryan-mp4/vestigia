package co.edu.uts.vestigia.usuarios.modelo;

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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "usuario", uniqueConstraints = {
        @UniqueConstraint(name = "uk_usuario_correo", columnNames = "correo")
})
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rol_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_usuario_rol"))
    private Rol rol;

    @NotBlank
    @Size(max = 120)
    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @NotBlank
    @Email
    @Size(max = 254)
    @Column(name = "correo", nullable = false, length = 254)
    private String correo;

    @NotBlank
    @Size(max = 60)
    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @NotNull
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected Usuario() {
    }

    public Usuario(Rol rol, String nombre, String correo, String passwordHash) {
        this.rol = Objects.requireNonNull(rol);
        this.nombre = Objects.requireNonNull(nombre).trim();
        this.correo = normalizarCorreo(correo);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.activo = true;
    }

    @PrePersist
    private void alCrear() {
        correo = normalizarCorreo(correo);
        if (creadoEn == null) {
            creadoEn = Instant.now();
        }
    }

    @PreUpdate
    private void alActualizar() {
        correo = normalizarCorreo(correo);
    }

    private static String normalizarCorreo(String correo) {
        return Objects.requireNonNull(correo).trim().toLowerCase(Locale.ROOT);
    }

    public void desactivar() {
        activo = false;
    }

    public void activar() {
        activo = true;
    }

    public Long getId() {
        return id;
    }

    public Rol getRol() {
        return rol;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isActivo() {
        return activo;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
