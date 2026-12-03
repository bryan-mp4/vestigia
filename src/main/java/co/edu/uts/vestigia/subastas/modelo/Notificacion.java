package co.edu.uts.vestigia.subastas.modelo;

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
import java.util.Objects;

@Entity
@Table(name = "notificacion", uniqueConstraints = {
        @UniqueConstraint(name = "uk_notificacion_usuario_clave", columnNames = {"usuario_id", "clave_evento"})
})
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_notificacion_usuario"))
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subasta_id",
            foreignKey = @ForeignKey(name = "fk_notificacion_subasta"))
    private Subasta subasta;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoNotificacion tipo;

    @NotNull
    @Column(name = "clave_evento", nullable = false, length = 120)
    private String claveEvento;

    @NotNull
    @Column(name = "mensaje", nullable = false, columnDefinition = "TEXT")
    private String mensaje;

    @NotNull
    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    @Column(name = "leida_en")
    private Instant leidaEn;

    protected Notificacion() {
    }

    public Notificacion(Usuario usuario, Subasta subasta, TipoNotificacion tipo, String claveEvento, String mensaje) {
        this.usuario = Objects.requireNonNull(usuario);
        this.subasta = subasta;
        this.tipo = Objects.requireNonNull(tipo);
        this.claveEvento = Objects.requireNonNull(claveEvento);
        this.mensaje = Objects.requireNonNull(mensaje);
    }

    @PrePersist
    private void alCrear() {
        if (creadaEn == null) {
            creadaEn = Instant.now();
        }
    }

    public void marcarLeida() {
        if (leidaEn == null) {
            leidaEn = Instant.now();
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

    public TipoNotificacion getTipo() {
        return tipo;
    }

    public String getClaveEvento() {
        return claveEvento;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }

    public Instant getLeidaEn() {
        return leidaEn;
    }

    public boolean isLeida() {
        return leidaEn != null;
    }
}
