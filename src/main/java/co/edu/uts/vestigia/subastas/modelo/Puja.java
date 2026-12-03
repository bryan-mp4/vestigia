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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "puja")
public class Puja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subasta_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_puja_subasta"))
    private Subasta subasta;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comprador_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_puja_comprador"))
    private Usuario comprador;

    @NotNull
    @Positive
    @Column(name = "monto_cop", nullable = false, updatable = false)
    private Long montoCop;

    @NotNull
    @Column(name = "fecha_hora", nullable = false, updatable = false)
    private Instant fechaHora;

    protected Puja() {
    }

    public Puja(Subasta subasta, Usuario comprador, Long montoCop, Instant fechaHora) {
        this.subasta = Objects.requireNonNull(subasta);
        this.comprador = Objects.requireNonNull(comprador);
        this.montoCop = Objects.requireNonNull(montoCop);
        this.fechaHora = Objects.requireNonNull(fechaHora);
    }

    @PrePersist
    private void alCrear() {
        if (fechaHora == null) {
            fechaHora = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Subasta getSubasta() {
        return subasta;
    }

    public Usuario getComprador() {
        return comprador;
    }

    public Long getMontoCop() {
        return montoCop;
    }

    public Instant getFechaHora() {
        return fechaHora;
    }
}
